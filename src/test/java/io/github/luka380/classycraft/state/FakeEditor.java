package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.controller.Selection;
import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

/** A diagram without a window. The mouse is moved by calling methods. */
public class FakeEditor implements DiagramEditor {

    private final Diagram diagram;
    private final StateManager stateManager;
    private final Selection selection = new Selection();
    Consumer<Graphics2D> overlay;
    double zoom = 1;
    final Point panned = new Point();
    public final List<DiagramElement> revealed = new ArrayList<>();

    public FakeEditor(Diagram diagram, StateManager stateManager) {
        this.diagram = diagram;
        this.stateManager = stateManager;
    }

    private static MouseInput input(double x, double y, int clicks, boolean extend) {
        return new MouseInput(new Point2D.Double(x, y), new Point((int) x, (int) y), clicks, extend);
    }

    public Point2D center(Interclass box) {
        Rectangle2D area = getScene().painterOf(box).getShape().getBounds2D();
        return new Point2D.Double(area.getCenterX(), area.getCenterY());
    }

    void press(Point2D at, int clicks, boolean extend) {
        stateManager.getCurrentState().mousePressed(input(at.getX(), at.getY(), clicks, extend), this);
    }

    void drag(double x, double y) {
        stateManager.getCurrentState().mouseDragged(input(x, y, 1, false), this);
    }

    void release(double x, double y) {
        stateManager.getCurrentState().mouseReleased(input(x, y, 1, false), this);
    }

    void click(Point2D at) {
        press(at, 1, false);
        release(at.getX(), at.getY());
    }

    void drag(Point2D from, double toX, double toY) {
        press(from, 1, false);
        drag((from.getX() + toX) / 2, (from.getY() + toY) / 2);
        drag(toX, toY);
        release(toX, toY);
    }

    void wheel(double rotation) {
        stateManager.getCurrentState().mouseWheelMoved(input(10, 10, 0, false), rotation, this);
    }

    @Override
    public Diagram getDiagram() {
        return diagram;
    }

    /** A new scene every time, because nothing here tells an old one about changes. */
    @Override
    public DiagramScene getScene() {
        return new DiagramScene(diagram);
    }

    @Override
    public Selection getSelection() {
        return selection;
    }

    @Override
    public void setOverlay(Consumer<Graphics2D> overlay) {
        this.overlay = overlay;
    }

    @Override
    public double getZoom() {
        return zoom;
    }

    @Override
    public void setZoom(double zoom, Point2D anchor) {
        this.zoom = zoom;
    }

    @Override
    public void reveal(Collection<DiagramElement> elements) {
        revealed.addAll(elements);
    }

    @Override
    public void zoomToFit() {
        zoom = 0.5;
    }

    @Override
    public void pan(int dx, int dy) {
        panned.translate(dx, dy);
    }
}
