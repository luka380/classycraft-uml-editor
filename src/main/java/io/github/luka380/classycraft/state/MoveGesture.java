package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Position;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Map;

/**
 * Drags boxes with the mouse. The model changes all the time, so that the view and the connections
 * follow; when the button is released, the whole way becomes one command.
 */
final class MoveGesture {

    private final DiagramController controller;
    private final DiagramEditor editor;
    private final Point2D start;
    private final Map<Interclass, Position> before;
    private final Rectangle2D area;

    MoveGesture(DiagramController controller, DiagramEditor editor, List<Interclass> boxes, Point2D start) {
        this.controller = controller;
        this.editor = editor;
        this.start = start;
        this.before = DiagramController.positions(boxes);
        this.area = boxes.stream().map(b -> editor.getScene().painterOf(b).getShape().getBounds2D())
                .reduce(Rectangle2D::createUnion).orElseGet(Rectangle2D.Double::new);
    }

    /** The boxes stop together at the edge of the drawing surface and keep their distances. */
    void dragTo(Point2D point) {
        int dx = (int) Math.round(Math.max(point.getX() - start.getX(), -Math.max(0, area.getX())));
        int dy = (int) Math.round(Math.max(point.getY() - start.getY(), -Math.max(0, area.getY())));
        before.forEach((box, position) -> box.setPosition(position.plus(dx, dy)));
    }

    void finish() {
        controller.move(editor.getDiagram(), before, DiagramController.positions(before.keySet()));
    }

    void cancel() {
        before.forEach(Interclass::setPosition);
    }
}
