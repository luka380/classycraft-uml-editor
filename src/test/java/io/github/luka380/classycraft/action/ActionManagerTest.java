package io.github.luka380.classycraft.action;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.TestApp;
import io.github.luka380.classycraft.controller.Dialogs.DiagramDetails;
import io.github.luka380.classycraft.controller.Dialogs.ProjectDetails;
import io.github.luka380.classycraft.controller.Dialogs.SaveChoice;
import io.github.luka380.classycraft.controller.EditorContext;
import io.github.luka380.classycraft.controller.FakeDialogs;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.state.FakeEditor;
import io.github.luka380.classycraft.state.StateManager;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.swing.Action;
import javax.swing.KeyStroke;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ActionManagerTest {

    @TempDir
    private Path home;
    private TestApp app;
    private EditorContext context;
    private ActionManager actions;
    private FakeEditor editor;
    private final List<ClassyNode> shown = new ArrayList<>();
    private boolean closed;
    private final Interclass order = at(umlClass("Order"), 100, 100);
    private final Interclass item = at(umlClass("Item"), 400, 150);
    private final Interclass bill = at(umlClass("Bill"), 900, 300);
    private final Diagram diagram = diagram("Main", order, item, bill, generalization(order, item));
    private final PackageNode shop = pack("shop", diagram);
    private final Project project = project("P", shop);

    @BeforeEach
    void start() {
        app = new TestApp(home).with(project);
        context = new EditorContext();
        StateManager states = new StateManager(app.diagrams, app.messageGenerator);
        Navigator navigator = new Navigator() {
            @Override
            public void select(ClassyNode node) {
                shown.add(node);
                context.setSelectedNode(node);
            }

            @Override
            public void open(ClassyNode node) {
                shown.add(node);
            }
        };
        actions = new ActionManager(context, app.commands, app.messageGenerator, states, app.projects, app.diagrams,
                app.files, navigator, app.dialogs::showAbout, () -> closed = true);
        editor = new FakeEditor(diagram, states);
    }

    private void openDiagram() {
        context.setSelectedNode(diagram);
        context.setOpenNode(shop);
        context.setEditor(editor);
    }

    private void select(Interclass... boxes) {
        editor.getSelection().set(List.of(boxes));
        actions.refresh();
    }

    private Set<ActionId> available() {
        EnumSet<ActionId> ids = EnumSet.allOf(ActionId.class);
        ids.removeIf(id -> !actions.get(id).isEnabled());
        return ids;
    }

    private void run(ActionId id) {
        assertTrue(actions.get(id).isEnabled(), id + " is not available");
        actions.get(id).actionPerformed(null);
    }

    @Test
    void everyActionHasATextAndNoTwoShareAKey() {
        List<KeyStroke> keys = Arrays.stream(ActionId.values()).map(ActionId::getKeyStroke)
                .filter(k -> k != null).toList();
        assertEquals(keys.size(), Set.copyOf(keys).size());
        for (ActionId id : ActionId.values()) {
            assertFalse(id.getLabel().isBlank());
            assertFalse(id.getHint().isBlank());
        }
    }

    @Test
    void onlyWhatIsPossibleIsAvailable() {
        assertEquals(EnumSet.of(ActionId.NEW_PROJECT, ActionId.OPEN, ActionId.EXIT, ActionId.ABOUT), available());
        context.setSelectedNode(project);
        assertTrue(available().containsAll(Set.of(ActionId.SAVE, ActionId.ADD_PACKAGE, ActionId.EXPORT_JAVA)));
        assertFalse(available().contains(ActionId.ADD_DIAGRAM));
        openDiagram();
        assertTrue(available().containsAll(Set.of(ActionId.ADD_DIAGRAM, ActionId.PRINT, ActionId.ZOOM_FIT)));
        assertFalse(available().contains(ActionId.DELETE));
        select(order);
        assertTrue(available().containsAll(Set.of(ActionId.DELETE, ActionId.EDIT_ELEMENT, ActionId.ROTATE)));
        assertFalse(available().contains(ActionId.ALIGN_LEFT));
        select(order, item);
        assertTrue(available().contains(ActionId.ALIGN_LEFT));
        assertFalse(available().contains(ActionId.EDIT_ELEMENT));
        assertFalse(available().contains(ActionId.DISTRIBUTE_VERTICALLY));
        assertFalse(available().contains(ActionId.UNDO));
    }

    /** Runs every action of the application in a situation where it is possible. */
    @ParameterizedTest
    @EnumSource
    void everyActionWorks(ActionId id) {
        openDiagram();
        select(order, item, bill);
        FakeDialogs dialogs = app.dialogs;
        String before = app.snapshot();
        boolean changesModel = true;
        switch (id) {
            case NEW_PROJECT -> dialogs.answer(new ProjectDetails("New", "Me", home));
            case ADD_PACKAGE, RENAME, EDIT_AUTHOR, EDIT_DESCRIPTION -> dialogs.answer("Changed");
            case ADD_DIAGRAM -> dialogs.answer(new DiagramDetails("New", null));
            case LOAD_TEMPLATE -> dialogs.answer(new Template("State", null));
            case EDIT_STYLE -> dialogs.answer(new ElementStyle(1, 2, 3, "Serif", 20));
            case EDIT_ELEMENT -> {
                select(order);
                dialogs.edit((Interclass i) -> i.setName("Changed"));
            }
            case PASTE -> run(ActionId.COPY);
            case RESET_SIZE -> {
                order.setSize(new Size(300, 300));
                before = app.snapshot();
            }
            case UNDO -> app.projects.rename(shop, "Changed");
            case REDO -> {
                app.projects.rename(shop, "Changed");
                app.commands.undo();
            }
            case DUPLICATE, CUT, DELETE, REMOVE, ROTATE, ARRANGE, ALIGN_LEFT, ALIGN_CENTER, ALIGN_RIGHT, ALIGN_TOP,
                 ALIGN_MIDDLE, ALIGN_BOTTOM, DISTRIBUTE_HORIZONTALLY, DISTRIBUTE_VERTICALLY -> {
                // These need no answer.
            }
            case SAVE, SAVE_AS -> {
                dialogs.answer(home.resolve("p.classyp"));
                changesModel = false;
            }
            case OPEN -> {
                project.markSaved(home, "");
                dialogs.answer(FakeDialogs.CANCEL);
                changesModel = false;
            }
            case SAVE_TEMPLATE -> {
                dialogs.answer("Mine");
                changesModel = false;
            }
            case EXPORT_IMAGE -> {
                dialogs.answer(home.resolve("d.png"));
                changesModel = false;
            }
            case EXPORT_JAVA, EDIT_FOLDER -> {
                dialogs.answer(home);
                changesModel = false;
            }
            default -> changesModel = false;
        }
        if (id == ActionId.UNDO) {
            before = app.snapshot();
        }
        actions.refresh();
        run(id);
        assertEquals(List.of(), app.takeProblems());
        if (id != ActionId.SAVE && id != ActionId.SAVE_AS && id != ActionId.OPEN) {
            assertEquals(changesModel, !before.equals(app.snapshot()), id + " changed the model: " + !changesModel);
        }
        switch (id) {
            case SAVE, SAVE_AS -> assertTrue(Files.exists(home.resolve("p.classyp")));
            case SAVE_TEMPLATE -> assertTrue(app.gallery.exists("Mine"));
            case EXPORT_IMAGE -> assertTrue(Files.exists(home.resolve("d.png")));
            case EXPORT_JAVA -> assertTrue(Files.exists(home.resolve("p/shop/main/Order.java")));
            case EDIT_FOLDER -> assertEquals(home, project.getFolder().orElseThrow());
            case PRINT -> assertEquals(List.of("Main"), app.printer.jobs);
            case EXIT -> assertTrue(closed);
            case ABOUT -> assertEquals(List.of("About"), dialogs.questions);
            case COPY -> assertTrue(app.diagrams.canPaste());
            case SELECT_ALL -> assertEquals(4, editor.getSelection().getElements().size());
            case ZOOM_IN -> assertEquals(1.25, editor.getZoom());
            case ZOOM_OUT -> assertEquals(0.8, editor.getZoom());
            case ZOOM_RESET -> assertEquals(1, editor.getZoom());
            case ZOOM_FIT -> assertEquals(0.5, editor.getZoom());
            case OPEN -> assertEquals(List.of("Open project"), dialogs.questions);
            default -> assertTrue(changesModel, "no check for " + id);
        }
    }

    @Test
    void undoShowsWhereTheChangeIs() {
        openDiagram();
        app.projects.rename(order, "Bill2");
        assertEquals("Undo \"Rename Order\"", actions.get(ActionId.UNDO).getValue(Action.NAME));
        run(ActionId.UNDO);
        assertEquals("Redo \"Rename Order\"", actions.get(ActionId.REDO).getValue(Action.NAME));
        assertEquals(1, shown.size());
        assertEquals(List.of("Undone: Rename Order"), app.takeNotifications());
    }

    @Test
    void savingWorksOnTheProjectThatWasChangedLast() {
        Project other = project("Other");
        app.with(other);
        other.markSaved(home.resolve("other.classyp"), "");
        project.markSaved(home.resolve("p.classyp"), "");
        openDiagram();
        context.setSelectedNode(other);
        select(order);
        run(ActionId.ROTATE);
        assertEquals(List.of(diagram), shown, "the tree must show which project is current");
        run(ActionId.SAVE);
        assertFalse(project.isChanged());
        assertEquals(List.of("Project P saved to " + home.resolve("p.classyp") + "."), app.takeNotifications());
    }

    @Test
    void removingAnUnsavedProjectAsksFirst() {
        context.setSelectedNode(project);
        app.dialogs.answer(SaveChoice.CANCEL);
        run(ActionId.REMOVE);
        assertEquals(1, app.explorer.getProjects().size());
        app.dialogs.answer(SaveChoice.DISCARD);
        run(ActionId.REMOVE);
        assertTrue(app.explorer.getProjects().isEmpty());
        app.commands.undo();
        assertEquals(1, app.explorer.getProjects().size());
    }
}
