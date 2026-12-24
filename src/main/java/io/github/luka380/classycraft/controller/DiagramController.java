package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.command.AddNodesCommand;
import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.command.EditElementsCommand;
import io.github.luka380.classycraft.command.MoveElementsCommand;
import io.github.luka380.classycraft.command.RemoveNodesCommand;
import io.github.luka380.classycraft.command.ReplaceNodeCommand;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionRules;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.factory.ElementFactory;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/** Everything that changes the elements of a diagram. */
public class DiagramController extends Controller {

    private static final int COPY_OFFSET = 30;

    private final Dialogs dialogs;
    private final ElementFactory factory;
    private List<DiagramElement> clipboard = List.of();
    private int pasteCount;

    public DiagramController(CommandManager commandManager, MessageGenerator messages, Dialogs dialogs,
                             ElementFactory factory) {
        super(commandManager, messages);
        this.dialogs = dialogs;
        this.factory = factory;
    }

    // ---- adding ----

    /** Asks for the details of a new box and adds it. */
    public Optional<Interclass> insert(Diagram diagram, InterclassType type, Position position) {
        Interclass box = factory.createInterclass(type, diagram.findFreeName(type + "1"), position);
        return dialogs.editInterclass("New " + type.getKind(), box,
                        edited -> diagram.requireNameFree(edited.getName(), null))
                .filter(edited -> execute(() -> new AddNodesCommand(
                        "Add " + type.getKind() + " " + edited.getName(), diagram, List.of(edited))));
    }

    /** Connects two boxes. A dialog only opens if the connection needs more than its two ends. */
    public Optional<Connection> connect(Diagram diagram, ConnectionType type, Interclass from, Interclass to) {
        Connection connection = factory.createConnection(type, from, to);
        if (connection instanceof Association association) {
            chooseFreeAttribute(association, diagram);
        }
        if (attempt(() -> {
            diagram.requireAllowed(connection, null);
            return connection;
        }).isEmpty()) {
            return Optional.empty();
        }
        boolean needsDetails = type.isAssociation() || !to.getTypeParameters().isEmpty();
        Optional<Connection> result = needsDetails
                ? dialogs.editConnection("New " + type.getKind(), connection, diagram.getInterclasses(),
                        edited -> diagram.requireAllowed(edited, null))
                : Optional.of(connection);
        return result.filter(c -> execute(() -> new AddNodesCommand(
                "Add " + c.getKind() + " " + c.getDisplayName(), diagram, List.of(c))));
    }

    private static void chooseFreeAttribute(Association association, Diagram diagram) {
        String wish = association.getAttributeName();
        String name = wish;
        for (int i = 2; !ConnectionRules.isAttributeNameFree(association.getFrom(), name,
                diagram.getConnections()); i++) {
            name = wish + i;
        }
        association.setAttribute(association.getAttributeVisibility(), name, association.getMultiplicity());
    }

    /** Adds copies of the elements of another diagram to the right of what is already there. */
    public List<DiagramElement> addTemplate(Diagram diagram, Diagram template, int freeX) {
        return addCopies("Add template " + template.getName(), diagram, template.getElements(), freeX, 0);
    }

    private List<DiagramElement> addCopies(String description, Diagram diagram,
                                           Collection<DiagramElement> originals, int dx, int dy) {
        List<DiagramElement> copies = ElementCopier.copy(originals);
        ElementCopier.prepareFor(diagram, copies, dx, dy);
        boolean added = !copies.isEmpty() && execute(() -> new AddNodesCommand(description, diagram, copies));
        return added ? copies : List.of();
    }

    // ---- copying ----

    /** Adds copies next to the given boxes, with the connections between them. */
    public List<DiagramElement> duplicate(Diagram diagram, Collection<DiagramElement> elements) {
        List<DiagramElement> originals = ElementCopier.withInnerConnections(diagram, elements);
        if (originals.isEmpty()) {
            report(SystemEvent.ACTION_NOT_ALLOWED, "Select at least one class, interface or enum to duplicate.");
            return List.of();
        }
        return addCopies("Duplicate " + describe(originals), diagram, originals, COPY_OFFSET, COPY_OFFSET);
    }

    public void copy(Diagram diagram, Collection<DiagramElement> elements) {
        List<DiagramElement> originals = ElementCopier.withInnerConnections(diagram, elements);
        if (originals.isEmpty()) {
            report(SystemEvent.ACTION_NOT_ALLOWED, "Select at least one class, interface or enum to copy.");
            return;
        }
        clipboard = ElementCopier.copy(originals);
        pasteCount = 0;
    }

    public void cut(Diagram diagram, Collection<DiagramElement> elements) {
        List<DiagramElement> originals = ElementCopier.withInnerConnections(diagram, elements);
        copy(diagram, elements);
        if (!originals.isEmpty()) {
            execute(() -> RemoveNodesCommand.forElements("Cut " + describe(originals), diagram, elements));
            // The place is free now, so the first paste may use it.
            pasteCount = -1;
        }
    }

    public boolean canPaste() {
        return !clipboard.isEmpty();
    }

    /** Every paste lands a little further away, so that copies do not cover each other. */
    public List<DiagramElement> paste(Diagram diagram) {
        pasteCount++;
        return addCopies("Paste " + describe(clipboard), diagram, clipboard,
                pasteCount * COPY_OFFSET, pasteCount * COPY_OFFSET);
    }

    // ---- changing ----

    public void edit(DiagramElement element) {
        Diagram diagram = element.getDiagram();
        String title = "Edit " + element.getKind();
        switch (element) {
            case Interclass box -> dialogs.editInterclass(title, box.copy(),
                            edited -> diagram.requireAllowedEdit(box, edited))
                    .filter(edited -> !edited.hasSameValues(box))
                    .ifPresent(edited -> execute(() -> new EditElementsCommand("Edit " + box.getKind() + " "
                            + box.getName(), diagram, ClassRename.edits(box, edited))));
            case Connection connection -> dialogs.editConnection(title, connection.copy(),
                            diagram.getInterclasses(), edited -> diagram.requireAllowed(edited, connection))
                    .filter(edited -> !edited.hasSameValues(connection))
                    .ifPresent(edited -> replace(connection, edited));
            default -> throw new IllegalArgumentException("Cannot edit a " + element.getKind());
        }
    }

    /** A connection of another type is another object, so it takes the place of the old one. */
    private void replace(Connection connection, Connection edited) {
        String description = "Edit " + connection.getKind() + " " + connection.getDisplayName();
        execute(() -> connection.getType() == edited.getType()
                ? new EditElementsCommand(description, connection.getDiagram(), Map.of(connection, edited))
                : new ReplaceNodeCommand(description, connection, edited));
    }

    public void delete(Diagram diagram, Collection<DiagramElement> elements) {
        if (!elements.isEmpty()) {
            execute(() -> RemoveNodesCommand.forElements("Delete " + describe(elements), diagram, elements));
        }
    }

    /** Records boxes that were moved, for example with the mouse. */
    public void move(Diagram diagram, Map<Interclass, Position> before, Map<Interclass, Position> after) {
        move("Move " + describe(after.keySet()), diagram, before, after);
    }

    private void move(String description, Diagram diagram, Map<Interclass, Position> before,
                      Map<Interclass, Position> after) {
        if (!before.equals(after)) {
            execute(() -> new MoveElementsCommand(description, diagram, before, after));
        }
    }

    public void resize(Interclass box, Size size) {
        changeAll("Resize " + box.getName(), box.getDiagram(), List.of(box), copy -> copy.setSize(size));
    }

    /** Lets the boxes be exactly as large as their text needs. */
    public void resetSize(Diagram diagram, Collection<Interclass> boxes) {
        changeAll("Fit size of " + describe(boxes), diagram, boxes, copy -> copy.setSize(Size.AUTOMATIC));
    }

    public void rotate(Diagram diagram, Collection<Interclass> boxes, int degrees) {
        changeAll("Rotate " + describe(boxes), diagram, boxes,
                copy -> copy.setRotation(copy.getRotation() + degrees));
    }

    public void editStyle(Diagram diagram, Collection<DiagramElement> elements) {
        if (elements.isEmpty()) {
            return;
        }
        ElementStyle current = elements.iterator().next().getStyle();
        dialogs.editStyle(current).ifPresent(style -> changeAll("Change look of " + describe(elements), diagram,
                elements, copy -> copy.setStyle(style)));
    }

    private <T extends DiagramElement> void changeAll(String description, Diagram diagram, Collection<T> elements,
                                                      Consumer<T> change) {
        Map<DiagramElement, DiagramElement> edits = new LinkedHashMap<>();
        for (T element : elements) {
            @SuppressWarnings("unchecked")
            T copy = (T) element.copy();
            change.accept(copy);
            if (!copy.hasSameValues(element)) {
                edits.put(element, copy);
            }
        }
        if (!edits.isEmpty()) {
            execute(() -> new EditElementsCommand(description, diagram, edits));
        }
    }

    // ---- arranging ----

    public void align(Diagram diagram, List<Interclass> boxes, Alignment alignment) {
        if (boxes.size() > 1) {
            move(alignment.toString(), diagram, positions(boxes), new Arranger(diagram).align(boxes, alignment));
        }
    }

    public void distribute(Diagram diagram, List<Interclass> boxes, boolean horizontally) {
        if (boxes.size() > 2) {
            move("Distribute " + describe(boxes), diagram, positions(boxes),
                    new Arranger(diagram).distribute(boxes, horizontally));
        }
    }

    public void arrange(Diagram diagram) {
        move("Arrange " + diagram.getName(), diagram, positions(diagram.getInterclasses()),
                new Arranger(diagram).arrange());
    }

    public static Map<Interclass, Position> positions(Collection<Interclass> boxes) {
        Map<Interclass, Position> positions = new LinkedHashMap<>();
        boxes.forEach(box -> positions.put(box, box.getPosition()));
        return positions;
    }

    private static String describe(Collection<? extends DiagramElement> elements) {
        if (elements.size() != 1) {
            return elements.size() + " elements";
        }
        DiagramElement only = elements.iterator().next();
        return only.getKind() + " " + only.getDisplayName();
    }
}
