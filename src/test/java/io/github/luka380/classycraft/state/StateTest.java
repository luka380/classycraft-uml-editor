package io.github.luka380.classycraft.state;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.TestApp;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class StateTest {

    @TempDir
    private Path home;
    private TestApp app;
    private StateManager states;
    private FakeEditor editor;
    private final Interclass order = at(umlClass("Order"), 100, 100);
    private final Interclass item = at(umlClass("Item"), 400, 100);
    private final Connection line = generalization(order, item);
    private final Diagram diagram = diagram("Main", order, item, line);
    private final Point2D nowhere = new Point2D.Double(700, 700);

    @BeforeEach
    void start() {
        app = new TestApp(home).with(project("P", pack("p", diagram)));
        states = new StateManager(app.diagrams, app.messageGenerator);
        editor = new FakeEditor(diagram, states);
    }

    private Point2D lineCenter() {
        Rectangle2D area = editor.getScene().painterOf(line).getShape().getBounds2D();
        return new Point2D.Double(area.getCenterX(), area.getCenterY());
    }

    @Test
    void clickingSelects() {
        editor.click(editor.center(order));
        assertEquals(Set.of(order), editor.getSelection().getElements());
        editor.press(lineCenter(), 1, true);
        assertEquals(Set.of(order, line), editor.getSelection().getElements());
        editor.press(editor.center(order), 1, true);
        assertEquals(Set.of(line), editor.getSelection().getElements());
        editor.click(nowhere);
        assertTrue(editor.getSelection().isEmpty());
        assertFalse(app.commands.canUndo());
    }

    @Test
    void aLassoSelectsWhatItTouches() {
        editor.press(new Point2D.Double(50, 50), 1, false);
        editor.drag(300, 300);
        assertNotNull(editor.overlay, "the lasso must be visible");
        editor.overlay.accept(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB).createGraphics());
        editor.release(300, 300);
        assertNull(editor.overlay);
        assertEquals(Set.of(order, line), editor.getSelection().getElements());
    }

    @ParameterizedTest
    @EnumSource(names = {"SELECT", "MOVE"})
    void draggingMovesEverythingSelectedInOneStep(Tool tool) {
        states.setTool(tool);
        editor.getSelection().set(List.of(order, item));
        Point2D start = editor.center(order);
        editor.drag(start, start.getX() + 60, start.getY() + 40);
        assertEquals(new Position(160, 140), order.getPosition());
        assertEquals(new Position(460, 140), item.getPosition());
        app.commands.undo();
        assertEquals(new Position(100, 100), order.getPosition());
        assertEquals(new Position(400, 100), item.getPosition());
        assertFalse(app.commands.canUndo());
    }

    @Test
    void boxesStopTogetherAtTheEdge() {
        editor.getSelection().set(List.of(order, item));
        Point2D start = editor.center(order);
        editor.drag(start, start.getX() - 5000, start.getY());
        assertEquals(300, item.getPosition().x() - order.getPosition().x());
        assertTrue(order.getPosition().x() <= 1);
    }

    @Test
    void theEscapeKeyTakesADragBack() {
        Point2D start = editor.center(order);
        editor.press(start, 1, false);
        editor.drag(500, 500);
        assertFalse(order.getPosition().equals(new Position(100, 100)));
        states.setTool(Tool.SELECT);
        assertEquals(new Position(100, 100), order.getPosition());
        editor.drag(600, 600);
        editor.release(600, 600);
        assertEquals(new Position(100, 100), order.getPosition());
        assertFalse(app.commands.canUndo());
    }

    @Test
    void theCornerOfTheSelectedBoxResizesIt() {
        editor.click(editor.center(order));
        Rectangle2D area = editor.getScene().painterOf(order).getShape().getBounds2D();
        editor.drag(new Point2D.Double(area.getMaxX(), area.getMaxY()), area.getX() + 250, area.getY() + 220);
        assertEquals(250, order.getSize().width(), 2);
        assertEquals(220, order.getSize().height(), 2);
        app.commands.undo();
        assertEquals(Size.AUTOMATIC, order.getSize());

        area = editor.getScene().painterOf(order).getShape().getBounds2D();
        editor.press(new Point2D.Double(area.getMaxX(), area.getMaxY()), 1, false);
        editor.drag(500, 500);
        states.cancel();
        assertEquals(Size.AUTOMATIC, order.getSize());
    }

    @Test
    void aDoubleClickAndTheEditToolOpenTheEditor() {
        app.dialogs.edit((Interclass i) -> i.setName("Bill")).edit((Connection c) -> c.setName("is a"));
        editor.press(editor.center(order), 2, false);
        states.setTool(Tool.EDIT);
        editor.click(lineCenter());
        editor.click(nowhere);
        assertEquals("Bill", order.getName());
        assertEquals("is a", line.getName());
    }

    @Test
    void moveToolOnEmptySpaceMovesTheView() {
        states.setTool(Tool.MOVE);
        editor.drag(nowhere, 650, 720);
        assertEquals(new Point(50, -20), editor.panned);
        assertFalse(app.commands.canUndo());
    }

    @ParameterizedTest
    @EnumSource(names = {"CLASS", "INTERFACE", "ENUM"})
    void addingABox(Tool tool) {
        states.setTool(tool);
        app.dialogs.edit((Interclass i) -> i.setName("New"));
        editor.click(nowhere);
        Interclass added = diagram.getInterclasses().getLast();
        assertEquals(tool.name(), added.getType().name());
        assertEquals(new Position(700, 700), added.getPosition());
        assertEquals(Set.of(added), editor.getSelection().getElements());
    }

    @ParameterizedTest
    @EnumSource(names = {"AGGREGATION", "COMPOSITION", "DEPENDENCY", "GENERALIZATION"})
    void addingAConnection(Tool tool) {
        diagram.removeChild(line);
        states.setTool(tool);
        app.dialogs.edit((Connection c) -> { });
        Point2D end = editor.center(item);
        editor.drag(editor.center(order), end.getX(), end.getY());
        Connection added = diagram.getConnections().getFirst();
        assertEquals(tool.name(), added.getType().name());
        assertEquals(order, added.getFrom());
        assertEquals(item, added.getTo());
        assertNull(editor.overlay);
    }

    @Test
    void aConnectionThatEndsNowhereIsExplained() {
        states.setTool(Tool.DEPENDENCY);
        editor.drag(editor.center(order), 700, 700);
        editor.drag(nowhere, 110, 110);
        assertEquals(2, app.takeProblems().size());
        assertEquals(1, diagram.getConnections().size());
    }

    @Test
    void deletingWithTheTool() {
        states.setTool(Tool.DELETE);
        editor.click(lineCenter());
        assertEquals(List.of(order, item), diagram.getElements());
        editor.getSelection().set(List.of(order, item));
        editor.click(editor.center(order));
        assertTrue(diagram.getElements().isEmpty());
        app.undoAll();
        assertEquals(3, diagram.getElements().size());
    }

    @Test
    void duplicatingWithTheTool() {
        states.setTool(Tool.DUPLICATE);
        editor.click(editor.center(order));
        assertEquals(4, diagram.getElements().size());
        assertEquals("Order2", editor.getSelection().getInterclasses().getFirst().getName());
    }

    @Test
    void zoomingWithTheTool() {
        states.setTool(Tool.ZOOM);
        editor.click(nowhere);
        assertEquals(1.25, editor.zoom, 0.001);
        editor.press(nowhere, 1, true);
        assertEquals(1, editor.zoom, 0.001);
        editor.wheel(-1);
        assertTrue(editor.zoom > 1);
        assertTrue(states.getCurrentState().usesWheel());
    }

    /** A state must cope with any event at any time, for example a release that began elsewhere. */
    @ParameterizedTest
    @EnumSource
    void loneEventsDoNothing(Tool tool) {
        states.setTool(tool);
        editor.drag(100, 100);
        editor.release(100, 100);
        states.cancel();
        if (tool != Tool.ZOOM) {
            editor.wheel(1);
        }
        assertEquals(List.of(), app.takeProblems());
        assertFalse(app.commands.canUndo());
        assertEquals(3, diagram.getElements().size());
    }
}
