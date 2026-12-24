package io.github.luka380.classycraft.view;

import static io.github.luka380.classycraft.Uml.association;
import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.action.ActionId;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.Snapshot;
import java.awt.Component;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The tools of the diagram, used with the real mouse. */
class EditorIT {

    @TempDir
    private Path home;
    private User user;
    private Diagram diagram;

    @AfterEach
    void stop() {
        user.close();
    }

    /** Starts with three classes: Order at 100,80, Item at 500,80 and Base at 300,350. */
    private void startWithDiagram() throws Exception {
        Interclass order = at(umlClass("Order", "-total: double"), 100, 80);
        Interclass item = at(umlClass("Item"), 500, 80);
        Interclass base = at(umlClass("Base"), 300, 350);
        Project project = project("Shop", pack("orders", diagram("Main", order, item, base,
                association(ConnectionType.COMPOSITION, order, item, "items", Multiplicity.MANY),
                generalization(order, base))));
        Path file = home.resolve("shop.classyp");
        new Serializer().saveProject(project, file);
        user = new User(home.resolve("settings"), Optional.of(file));
        user.waitFor("the project", () -> !user.explorer().getProjects().isEmpty());
        user.get("canvas");
        diagram = (Diagram) user.explorer().stream().filter(Diagram.class::isInstance).findFirst().orElseThrow();
    }

    private Interclass box(String name) {
        return diagram.getInterclasses().stream().filter(i -> i.getName().equals(name)).findFirst().orElseThrow();
    }

    private Set<?> selected() {
        DiagramView view = user.view();
        return User.onEdt(() -> Set.copyOf(view.getSelection().getElements()));
    }

    private String snapshot() {
        return User.onEdt(() -> Snapshot.of(user.explorer()));
    }

    /** From an empty window to a diagram with every kind of element, only by hand. */
    @Test
    void aDiagramIsBuiltFromNothing() throws Exception {
        user = new User(home, Optional.empty());
        user.click("hint-NEW_PROJECT");
        user.fill("name", "Shop");
        user.fill("author", "Ana");
        user.ok();
        user.click("hint-ADD_PACKAGE");
        user.type("orders");
        user.ok();
        user.click("hint-ADD_DIAGRAM");
        user.type("Main");
        user.key(KeyEvent.VK_ENTER);
        user.get("canvas");
        diagram = (Diagram) user.explorer().stream().filter(Diagram.class::isInstance).findFirst().orElseThrow();
        assertEquals("Main", diagram.getName());
        assertEquals("Ana", diagram.getProject().orElseThrow().getAuthor());

        addClass();
        addInterface();
        addEnum();
        assertEquals(3, diagram.getInterclasses().size());

        user.click("tool-generalization");
        user.drag(box("Order"), box("Priced"));
        user.waitFor("the generalization", () -> diagram.getConnections().size() == 1);

        user.click("tool-aggregation");
        user.drag(box("Order"), box("State"));
        user.fill("attribute", "state");
        user.ok();
        user.click("tool-composition");
        user.drag(box("Order"), box("Order"));
        user.fill("attribute", "parts");
        user.ok();
        user.click("tool-dependency");
        user.drag(box("State"), box("Priced"));
        user.waitFor("four connections", () -> diagram.getConnections().size() == 4);
        assertEquals("state", ((Association) diagram.getConnections().get(1)).getAttributeName());

        String end = snapshot();
        for (int i = 0; i < 10; i++) {
            user.ctrl(KeyEvent.VK_Z);
        }
        assertTrue(user.explorer().getProjects().isEmpty());
        for (int i = 0; i < 10; i++) {
            user.ctrl(KeyEvent.VK_Y);
        }
        assertEquals(end, snapshot());
    }

    private void addClass() {
        user.click("tool-class");
        user.moveTo(100, 100);
        user.click();
        user.fill("name", "Order");
        user.click("attribute-add");
        user.fill("name", "tags");
        user.fill("type", "Map<String, List<Integer>>");
        user.ok();
        user.click("constructor-add");
        user.click("parameter-add");
        user.fill("name", "total");
        user.fill("type", "double");
        user.ok();
        user.ok();
        user.click("method-add");
        user.fill("name", "pay");
        user.fill("type", "boolean");
        user.ok();
        user.ok();
        UmlClass order = (UmlClass) box("Order");
        assertEquals("[- tags: Map<String, List<Integer>>]", order.getAttributes().toString());
        assertEquals("[+ «create» (total: double)]", order.getConstructors().toString());
        assertEquals("[+ pay(): boolean]", order.getMethods().toString());
        assertEquals(new Position(100, 100), order.getPosition());
    }

    private void addInterface() {
        user.click("tool-interface");
        user.moveTo(550, 80);
        user.click();
        user.fill("name", "Priced");
        user.click("method-add");
        user.fill("name", "price");
        user.fill("type", "double");
        user.ok();
        user.ok();
        assertTrue(((UmlInterface) box("Priced")).getMethods().getFirst().isAbstract());
    }

    private void addEnum() {
        user.click("tool-enum");
        user.moveTo(500, 400);
        user.click();
        user.fill("name", "State");
        for (String value : List.of("NEW", "PAID")) {
            user.click("value-add");
            user.type(value);
            user.ok();
        }
        user.ok();
        assertEquals(List.of("NEW", "PAID"), ((UmlEnum) box("State")).getValues());
    }

    @Test
    void aMistakeInADialogIsExplainedAndNothingTypedIsLost() throws Exception {
        startWithDiagram();
        user.click("tool-class");
        user.moveTo(600, 400);
        user.click();
        user.fill("name", "Order");
        user.click("ok");
        assertTrue(((JTextArea) user.get("error")).getText().contains("Order"));
        user.fill("name", "Order Item");
        user.click("ok");
        user.waitFor("the new message",
                () -> ((JTextArea) user.get("error")).getText().contains("not a valid Java class name"));
        user.fill("name", "OrderItem");
        user.ok();
        assertEquals(new Position(600, 400), box("OrderItem").getPosition());
    }

    @Test
    void draggingAToolIntoTheDiagramAddsABox() throws Exception {
        startWithDiagram();
        user.moveTo(user.get("tool-enum"), new Point(10, 10));
        user.press();
        user.moveTo(user.get("tool-enum"), new Point(-20, 40));
        user.moveTo(700, 420);
        user.moveTo(650, 400);
        user.release();
        user.fill("name", "Dropped");
        user.ok();
        assertEquals(new Position(650, 400), box("Dropped").getPosition());
    }

    @Test
    void selectingMovingAndTakingBack() throws Exception {
        startWithDiagram();
        String start = snapshot();
        user.click(box("Order"));
        assertEquals(Set.of(box("Order")), selected());
        user.holding(KeyEvent.VK_CONTROL, () -> user.click(box("Item")));
        assertEquals(Set.of(box("Order"), box("Item")), selected());

        Connection line = diagram.getConnections().getFirst();
        DiagramView view = user.view();
        Point before = User.onEdt(() -> view.locate(line));
        user.drag(box("Order"), 60, 90);
        assertEquals(new Position(160, 170), box("Order").getPosition());
        assertEquals(new Position(560, 170), box("Item").getPosition());
        Point after = User.onEdt(() -> view.locate(line));
        assertEquals(new Point(before.x + 60, before.y + 90), after, "the connection must follow");
        user.click("button-UNDO");
        assertEquals(start, snapshot());

        user.moveTo(box("Base"));
        user.press();
        user.moveTo(600, 500);
        assertFalse(new Position(300, 350).equals(box("Base").getPosition()));
        user.key(KeyEvent.VK_ESCAPE);
        user.release();
        assertEquals(start, snapshot());

        user.drag(80, 60, 700, 200);
        assertEquals(4, selected().size(), "two boxes and two connections");
        user.moveTo(800, 500);
        user.click();
        assertEquals(Set.of(), selected());
        user.ctrl(KeyEvent.VK_A);
        assertEquals(5, selected().size());
    }

    @Test
    void resizingAtTheCorner() throws Exception {
        startWithDiagram();
        user.click(box("Base"));
        DiagramView view = user.view();
        var area = User.onEdt(() -> view.getScene().painterOf(box("Base")).getShape().getBounds());
        user.drag(area.x + area.width, area.y + area.height, area.x + 220, area.y + 150);
        assertEquals(220, box("Base").getSize().width(), 2);
        assertEquals(150, box("Base").getSize().height(), 2);
        user.ctrl(KeyEvent.VK_Z);
        assertEquals(Size.AUTOMATIC, box("Base").getSize());
    }

    @Test
    void editingWithADoubleClick() throws Exception {
        startWithDiagram();
        user.click(box("Order"));
        user.click();
        user.fill("name", "Bill");
        user.click("attribute-list");
        user.close(user.get("ok"));
        assertEquals("Bill", diagram.getConnections().getFirst().getFrom().getName());
        user.click(diagram.getConnections().getFirst());
        user.click();
        user.fill("label", "holds");
        user.ok();
        assertEquals("holds", diagram.getConnections().getFirst().getName());
        user.ctrl(KeyEvent.VK_Z);
        user.ctrl(KeyEvent.VK_Z);
        assertEquals("Order", diagram.getConnections().getFirst().getFrom().getName());
    }

    @Test
    void copyingAndDeleting() throws Exception {
        startWithDiagram();
        user.click(box("Order"));
        user.ctrl(KeyEvent.VK_C);
        user.ctrl(KeyEvent.VK_V);
        user.ctrl(KeyEvent.VK_D);
        assertEquals(5, diagram.getInterclasses().size());
        user.click("tool-duplicate");
        user.click(box("Base"));
        assertEquals("Base2", diagram.getInterclasses().getLast().getName());
        user.click("tool-delete");
        user.click(box("Item"));
        assertEquals(1, diagram.getConnections().size());
        user.key(KeyEvent.VK_ESCAPE);
        user.ctrl(KeyEvent.VK_A);
        user.key(KeyEvent.VK_DELETE);
        assertTrue(diagram.getElements().isEmpty());
        user.ctrl(KeyEvent.VK_Z);
        assertFalse(diagram.getElements().isEmpty());
        assertEquals(5, diagram.getInterclasses().size());
        user.click(box("Order"));
        user.ctrl(KeyEvent.VK_X);
        assertEquals(4, diagram.getInterclasses().size());
    }

    @Test
    void zoomingAndMovingTheView() throws Exception {
        startWithDiagram();
        DiagramView view = user.view();
        user.click("tool-zoom");
        user.moveTo(box("Item"));
        user.click();
        assertEquals(1.25, view.getZoom(), 0.001);
        user.holding(KeyEvent.VK_SHIFT, user::click);
        assertEquals(1, view.getZoom(), 0.001);
        user.wheel(-3);
        assertTrue(view.getZoom() > 1.2);
        user.click("button-ZOOM_RESET");
        assertEquals(1, view.getZoom(), 0.001);
        user.key(KeyEvent.VK_ESCAPE);
        user.moveTo(box("Item"));
        user.holding(KeyEvent.VK_CONTROL, () -> user.wheel(-4));
        assertTrue(view.getZoom() > 1.4);
        Interclass underMouse = User.onEdt(() -> view.getScene().interclassAt(
                view.getCanvas().toDiagram(view.getCanvas().getMousePosition())).orElseThrow());
        assertEquals(box("Item"), underMouse, "the point under the mouse must stay");

        user.ctrl(KeyEvent.VK_9);
        for (Interclass box : diagram.getInterclasses()) {
            Point place = User.onEdt(() -> view.locate(box));
            assertTrue(User.onEdt(() -> view.getCanvas().getVisibleRect().contains(place)), box.getName());
        }
        user.click(box("Base"));
        assertEquals(Set.of(box("Base")), selected(), "clicks must still hit after zooming");

        user.click("tool-move");
        Point before = User.onEdt(() -> screen(view, box("Base")));
        user.drag(700, 40, 640, 90);
        Point after = User.onEdt(() -> screen(view, box("Base")));
        assertEquals(new Point(before.x - 60, before.y + 50), after);
    }

    private static Point screen(DiagramView view, Interclass box) {
        Point place = view.locate(box);
        Point corner = view.getCanvas().getLocationOnScreen();
        return new Point(corner.x + place.x, corner.y + place.y);
    }

    @Test
    void theContextMenuWorksOnWhatWasClicked() throws Exception {
        startWithDiagram();
        user.moveTo(box("Item"));
        user.rightClick();
        user.click("item-DELETE");
        assertEquals(List.of("Order", "Base"), diagram.getInterclasses().stream().map(Interclass::getName).toList());
    }

    @Test
    void escapeClosesMenusBeforeItChangesTheTool() throws Exception {
        startWithDiagram();
        user.click("tool-class");
        user.click("menu-Edit");
        user.get("item-SELECT_ALL");
        user.key(KeyEvent.VK_ESCAPE);
        user.waitFor("the menu to close", () -> !user.isVisible("item-SELECT_ALL"));
        user.moveTo(box("Item"));
        user.rightClick();
        user.click("menu-Arrange");
        user.get("item-ALIGN_LEFT");
        // Swing also opens a submenu a moment after the mouse has reached it.
        Thread.sleep(400);
        user.key(KeyEvent.VK_ESCAPE);
        user.waitFor("the submenu to close", () -> !user.isVisible("item-ALIGN_LEFT"));
        assertTrue(user.isVisible("item-CUT"));
        user.key(KeyEvent.VK_ESCAPE);
        user.waitFor("the context menu to close", () -> !user.isVisible("item-CUT"));
        user.moveTo(700, 450);
        user.click();
        user.close(user.get("cancel"));
        user.key(KeyEvent.VK_ESCAPE);
        user.click();
        assertFalse(user.isVisible("cancel"), "without a menu, Escape goes back to the select tool");
    }

    @Test
    void backspaceDeletesLikeDelete() throws Exception {
        startWithDiagram();
        user.click(box("Item"));
        user.key(KeyEvent.VK_BACK_SPACE);
        assertEquals(List.of("Order", "Base"), diagram.getInterclasses().stream().map(Interclass::getName).toList());
        user.click(box("Order"));
        user.clickTree("Main");
        user.key(KeyEvent.VK_F2);
        user.key(KeyEvent.VK_BACK_SPACE);
        user.key(KeyEvent.VK_BACK_SPACE);
        user.type("New");
        user.key(KeyEvent.VK_ENTER);
        assertEquals("New", diagram.getName());
        assertEquals(2, diagram.getInterclasses().size(), "in a text field the key only deletes letters");
        user.key(KeyEvent.VK_BACK_SPACE);
        user.waitFor("the diagram to go", () -> diagram.getParent() == null);
    }

    @Test
    void whatIsInsertedComesIntoView() throws Exception {
        startWithDiagram();
        user.ctrl(KeyEvent.VK_T);
        user.get("templates");
        for (int i = 0; i < 4; i++) {
            user.key(KeyEvent.VK_DOWN);
        }
        user.ok();
        user.waitFor("the template", () -> diagram.getInterclasses().size() > 3);
        DiagramView view = user.view();
        for (Interclass box : diagram.getInterclasses().subList(3, diagram.getInterclasses().size())) {
            assertTrue(User.onEdt(() -> view.getCanvas().getVisibleRect().contains(view.locate(box))), box.getName());
        }
    }

    @Test
    void aVeryLargeDiagramFitsAndCanBeMoved() throws Exception {
        Interclass[] boxes = IntStream.range(0, 900).mapToObj(i ->
                at(umlClass("Class" + i, "-name: String"), i % 30 * 160, i / 30 * 120)).toArray(Interclass[]::new);
        Path file = home.resolve("large.classyp");
        new Serializer().saveProject(project("Large", pack("p", diagram("d", boxes))), file);
        user = new User(home.resolve("settings"), Optional.of(file));
        DiagramView view = user.view();
        diagram = view.getDiagram();
        user.key(KeyEvent.VK_L, KeyEvent.VK_CONTROL, KeyEvent.VK_SHIFT);
        user.ctrl(KeyEvent.VK_9);
        Rectangle visible = User.onEdt(() -> view.getCanvas().getVisibleRect());
        for (Interclass box : diagram.getInterclasses()) {
            assertTrue(visible.contains(User.onEdt(() -> view.locate(box))), box.getName());
        }
        user.ctrl(KeyEvent.VK_Z);
        user.ctrl(KeyEvent.VK_0);
        user.ctrl(KeyEvent.VK_A);
        long time = User.onEdt(() -> {
            long start = System.nanoTime();
            for (int step = 1; step <= 5; step++) {
                for (Interclass box : diagram.getInterclasses()) {
                    box.setPosition(box.getPosition().plus(3, 3));
                }
            }
            return System.nanoTime() - start;
        });
        assertTrue(time < Duration.ofMillis(1500).toNanos(), "five steps took " + Duration.ofNanos(time));
    }

    @Test
    void aNumberThatIsNotAllowedIsExplained() throws Exception {
        startWithDiagram();
        user.click(box("Order"));
        user.key(KeyEvent.VK_F4);
        user.click(user.get("editor-tabs"), new Point(140, 15));
        user.fill("rotation", "999");
        user.click("height");
        user.click("ok");
        assertEquals("\"Rotation in degrees\" must be a whole number from 0 to 359.",
                ((JTextArea) user.get("error")).getText());
        user.fill("rotation", "4x");
        user.click("ok");
        assertTrue(user.isVisible("ok"), "part of a number is no number");
        user.fill("rotation", "45");
        user.key(KeyEvent.VK_ENTER);
        user.waitFor("the dialog to close", () -> user.dialog().isEmpty());
        assertEquals(45, box("Order").getRotation());
    }

    /** Swing components have keys of their own, which would never arrive at the menu bar. */
    @Test
    void noComponentKeepsAShortcutForItself() throws Exception {
        startWithDiagram();
        Set<String> wanted = Set.of("DELETE in tree", "RENAME in tree");
        Set<String> found = new TreeSet<>();
        for (String name : List.of("canvas", "tree")) {
            JComponent focused = (JComponent) user.get(name);
            for (ActionId id : ActionId.values()) {
                if (id.getKeyStroke() == null) {
                    continue;
                }
                for (Component c = focused; c instanceof JComponent part; c = c.getParent()) {
                    int condition = c == focused ? JComponent.WHEN_FOCUSED
                            : JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT;
                    Object key = part.getInputMap(condition).get(id.getKeyStroke());
                    if (key != null && part.getActionMap().get(key) != null) {
                        found.add(id + " in " + name);
                    }
                }
            }
        }
        assertEquals(wanted, found);
    }

    @Test
    void coloursAndFont() throws Exception {
        startWithDiagram();
        user.click(box("Order"));
        user.key(KeyEvent.VK_F7);
        user.fill("line-width", "4");
        user.click("fill-color");
        user.waitFor("the colour window", () -> user.dialog().orElseThrow().getTitle().equals("Choose a colour"));
        user.close(user.button("Cancel"));
        user.ok();
        assertEquals(4, box("Order").getStyle().lineWidth());
        user.click("button-UNDO");
        assertEquals(1, box("Order").getStyle().lineWidth());
    }

    @Test
    void arrangingFromTheMenu() throws Exception {
        startWithDiagram();
        user.ctrl(KeyEvent.VK_A);
        user.menu("Diagram", "ALIGN_TOP");
        assertEquals(1, diagram.getInterclasses().stream().map(i -> i.getPosition().y()).distinct().count());
        user.menu("Diagram", "DISTRIBUTE_HORIZONTALLY");
        user.menu("Diagram", "ROTATE");
        assertEquals(90, box("Base").getRotation());
        user.menu("Diagram", "ARRANGE");
        assertTrue(box("Base").getPosition().y() < box("Order").getPosition().y());
        user.menu("Edit", "UNDO");
        user.menu("Edit", "UNDO");
        assertEquals(0, box("Base").getRotation());
    }
}
