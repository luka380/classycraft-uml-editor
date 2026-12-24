package io.github.luka380.classycraft.action;

import io.github.luka380.classycraft.command.Command;
import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.controller.Alignment;
import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.controller.EditorContext;
import io.github.luka380.classycraft.controller.FileController;
import io.github.luka380.classycraft.controller.ProjectController;
import io.github.luka380.classycraft.controller.Selection;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.state.StateManager;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.swing.Action;

/** Connects every {@link ActionId} with what it does and with the moments in which it is possible. */
public class ActionManager {

    private static final double ZOOM_STEP = 1.25;

    private final Map<ActionId, ClassyAction> actions = new EnumMap<>(ActionId.class);
    private final EditorContext context;
    private final CommandManager commandManager;
    private final MessageGenerator messages;
    private final StateManager stateManager;
    private final ProjectController projects;
    private final DiagramController diagrams;
    private final FileController files;
    private final Navigator navigator;

    /**
     * @param showAbout shows who made the application
     * @param exit      closes the application, if the user agrees
     */
    public ActionManager(EditorContext context, CommandManager commandManager, MessageGenerator messages,
                         StateManager stateManager, ProjectController projects, DiagramController diagrams,
                         FileController files, Navigator navigator, Runnable showAbout, Runnable exit) {
        this.context = context;
        this.commandManager = commandManager;
        this.messages = messages;
        this.stateManager = stateManager;
        this.projects = projects;
        this.diagrams = diagrams;
        this.files = files;
        this.navigator = navigator;
        addFileActions();
        addProjectActions();
        addEditActions();
        addArrangeActions();
        addViewActions();
        add(ActionId.ABOUT, () -> true, showAbout);
        add(ActionId.EXIT, () -> true, exit);
        context.addSubscriber(c -> refresh());
        commandManager.addSubscriber(command -> {
            command.ifPresent(this::follow);
            refresh();
        });
        refresh();
    }

    public Action get(ActionId id) {
        return actions.get(id);
    }

    /** Must be called when the selection of a diagram or the state of a project has changed. */
    public final void refresh() {
        actions.values().forEach(ClassyAction::refresh);
        get(ActionId.UNDO).putValue(Action.NAME, "Undo"
                + commandManager.getUndoDescription().map(d -> " \"" + d + "\"").orElse(""));
        get(ActionId.REDO).putValue(Action.NAME, "Redo"
                + commandManager.getRedoDescription().map(d -> " \"" + d + "\"").orElse(""));
    }

    /** Saving and exporting work on the current project, so a change makes its project the current one. */
    private void follow(Command command) {
        Project project = command.getProject();
        if (project.getParent() != null && context.getProject().orElse(null) != project) {
            navigator.select(command.getPlace() instanceof ProjectExplorer ? project : command.getPlace());
        }
    }

    private void add(ActionId id, BooleanSupplier available, Runnable work) {
        actions.put(id, new ClassyAction(id, available, () -> {
            stateManager.cancel();
            work.run();
            refresh();
        }));
    }

    // ---- actions that need something to work on ----

    private void onProject(ActionId id, Consumer<Project> work) {
        add(id, () -> context.getProject().isPresent(), () -> context.getProject().ifPresent(work));
    }

    private void onNode(ActionId id, Consumer<ClassyNode> work) {
        add(id, () -> context.getSelectedNode().isPresent(), () -> context.getSelectedNode().ifPresent(work));
    }

    private void onDiagram(ActionId id, Consumer<Diagram> work) {
        add(id, () -> context.getDiagram().isPresent(), () -> context.getDiagram().ifPresent(work));
    }

    private void onEditor(ActionId id, Consumer<DiagramEditor> work) {
        add(id, () -> context.getEditor().isPresent(), () -> context.getEditor().ifPresent(work));
    }

    private void onSelection(ActionId id, Predicate<Selection> available, BiConsumer<Diagram, Selection> work) {
        add(id, () -> context.getEditor().map(DiagramEditor::getSelection).filter(available).isPresent(),
                () -> context.getEditor().ifPresent(e -> work.accept(e.getDiagram(), e.getSelection())));
    }

    /** Boxes only: at least the given number of them must be selected. */
    private void onBoxes(ActionId id, int minimum, BiConsumer<Diagram, Selection> work) {
        onSelection(id, s -> s.getInterclasses().size() >= minimum, work);
    }

    private static List<DiagramElement> elementsOf(Selection selection) {
        return List.copyOf(selection.getElements());
    }

    // ---- the actions ----

    private void addFileActions() {
        add(ActionId.NEW_PROJECT, () -> true, () -> projects.newProject().ifPresent(navigator::open));
        add(ActionId.OPEN, () -> true, () -> files.open().ifPresent(this::openFirstPackage));
        onProject(ActionId.SAVE, files::save);
        onProject(ActionId.SAVE_AS, files::saveAs);
        onEditor(ActionId.LOAD_TEMPLATE, editor -> select(editor, files.loadTemplate(editor.getDiagram())));
        onDiagram(ActionId.SAVE_TEMPLATE, files::saveAsTemplate);
        onDiagram(ActionId.EXPORT_IMAGE, files::exportImage);
        onProject(ActionId.EXPORT_JAVA, files::exportJava);
        onDiagram(ActionId.PRINT, files::print);
    }

    /** Shows something useful right after a project was opened. */
    public void openFirstPackage(Project project) {
        navigator.open(project.stream().filter(Diagram.class::isInstance).findFirst().orElse(project));
    }

    private void addProjectActions() {
        add(ActionId.ADD_PACKAGE, () -> parentForPackage().isPresent(),
                () -> parentForPackage().flatMap(projects::addPackage).ifPresent(navigator::open));
        add(ActionId.ADD_DIAGRAM, () -> parentForDiagram().isPresent(),
                () -> parentForDiagram().flatMap(projects::addDiagram).ifPresent(navigator::open));
        onNode(ActionId.RENAME, projects::rename);
        onProject(ActionId.EDIT_AUTHOR, projects::editAuthor);
        onProject(ActionId.EDIT_FOLDER, projects::editFolder);
        onDiagram(ActionId.EDIT_DESCRIPTION, projects::editDescription);
        onNode(ActionId.REMOVE, node -> {
            if (!(node instanceof Project project) || files.mayClose(project)) {
                projects.remove(node);
            }
        });
    }

    /** The nearest project or package, starting at the selected node. */
    private Optional<ClassyNodeComposite> parentForPackage() {
        return parent(node -> node instanceof Project || node instanceof PackageNode);
    }

    private Optional<PackageNode> parentForDiagram() {
        return parent(PackageNode.class::isInstance).map(PackageNode.class::cast);
    }

    private Optional<ClassyNodeComposite> parent(Predicate<ClassyNode> wanted) {
        ClassyNode node = context.getSelectedNode().filter(n -> !(n instanceof ProjectExplorer))
                .orElseGet(() -> context.getOpenNode().orElse(null));
        while (node != null && !wanted.test(node)) {
            node = node.getParent();
        }
        return Optional.ofNullable((ClassyNodeComposite) node);
    }

    private void addEditActions() {
        add(ActionId.UNDO, commandManager::canUndo,
                () -> commandManager.undo().ifPresent(c -> reveal(c, SystemEvent.COMMAND_UNDONE)));
        add(ActionId.REDO, commandManager::canRedo,
                () -> commandManager.redo().ifPresent(c -> reveal(c, SystemEvent.COMMAND_REDONE)));
        onBoxes(ActionId.CUT, 1, (diagram, selection) -> diagrams.cut(diagram, elementsOf(selection)));
        onBoxes(ActionId.COPY, 1, (diagram, selection) -> diagrams.copy(diagram, elementsOf(selection)));
        add(ActionId.PASTE, () -> context.getEditor().isPresent() && diagrams.canPaste(), () -> context.getEditor()
                .ifPresent(editor -> select(editor, diagrams.paste(editor.getDiagram()))));
        onBoxes(ActionId.DUPLICATE, 1, (diagram, selection) ->
                context.getEditor().ifPresent(e -> select(e, diagrams.duplicate(diagram, elementsOf(selection)))));
        onSelection(ActionId.DELETE, s -> !s.isEmpty(),
                (diagram, selection) -> diagrams.delete(diagram, elementsOf(selection)));
        onEditor(ActionId.SELECT_ALL, editor -> editor.getSelection().set(editor.getDiagram().getElements()));
        onSelection(ActionId.EDIT_ELEMENT, s -> s.getElements().size() == 1,
                (diagram, selection) -> diagrams.edit(selection.getElements().iterator().next()));
        onSelection(ActionId.EDIT_STYLE, s -> !s.isEmpty(),
                (diagram, selection) -> diagrams.editStyle(diagram, elementsOf(selection)));
    }

    private static void select(DiagramEditor editor, List<DiagramElement> added) {
        if (!added.isEmpty()) {
            editor.getSelection().set(added);
            editor.reveal(added);
        }
    }

    /** Undo can change a diagram that is not visible; the user should see what happens. */
    private void reveal(Command command, SystemEvent event) {
        ClassyNode place = command.getPlace();
        if (place instanceof Diagram || place instanceof PackageNode) {
            navigator.open(place);
        } else {
            navigator.select(place);
        }
        messages.generate(event, command.getDescription());
    }

    private void addArrangeActions() {
        for (Alignment alignment : Alignment.values()) {
            onBoxes(ActionId.valueOf("ALIGN_" + alignment.name()), 2, (diagram, selection) ->
                    diagrams.align(diagram, selection.getInterclasses(), alignment));
        }
        onBoxes(ActionId.DISTRIBUTE_HORIZONTALLY, 3, (diagram, selection) ->
                diagrams.distribute(diagram, selection.getInterclasses(), true));
        onBoxes(ActionId.DISTRIBUTE_VERTICALLY, 3, (diagram, selection) ->
                diagrams.distribute(diagram, selection.getInterclasses(), false));
        onBoxes(ActionId.ROTATE, 1, (diagram, selection) ->
                diagrams.rotate(diagram, selection.getInterclasses(), 90));
        onBoxes(ActionId.RESET_SIZE, 1, (diagram, selection) ->
                diagrams.resetSize(diagram, selection.getInterclasses()));
        add(ActionId.ARRANGE, () -> context.getDiagram().filter(d -> !d.getElements().isEmpty()).isPresent(),
                () -> context.getDiagram().ifPresent(diagrams::arrange));
    }

    private void addViewActions() {
        onEditor(ActionId.ZOOM_IN, editor -> editor.setZoom(editor.getZoom() * ZOOM_STEP, null));
        onEditor(ActionId.ZOOM_OUT, editor -> editor.setZoom(editor.getZoom() / ZOOM_STEP, null));
        onEditor(ActionId.ZOOM_RESET, editor -> editor.setZoom(1, null));
        onEditor(ActionId.ZOOM_FIT, DiagramEditor::zoomToFit);
    }
}
