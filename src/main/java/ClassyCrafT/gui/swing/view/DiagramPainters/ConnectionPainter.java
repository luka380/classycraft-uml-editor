package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.controller.PointHelper;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;

import java.awt.*;
import java.awt.geom.Line2D;

public class ConnectionPainter extends AbstractElementPainter {
    Point s;
    Point e;

    public ConnectionPainter(Connection connection) {
        super(connection);
    }

    @Override
    public void paint(Graphics2D g) {
        Connection connection = (Connection) this.diagramElement;

        Point from = connection.from.getPosition();
        Point to = connection.to.getPosition();
        Dimension fromd = connection.from.getSize();
        Dimension tod = connection.to.getSize();
        Point fromCenter = new Point(from.x + fromd.width / 2, from.y + fromd.height / 2);

        s = PointHelper.compMin(fromCenter).
                min(new Point(to.getLocation().x + tod.width / 2, to.getLocation().y), tod.height / 2).
                min(new Point(to.getLocation().x + tod.width / 2, to.getLocation().y + tod.height), tod.height / 2).
                min(new Point(to.getLocation().x, to.getLocation().y + tod.height / 2), tod.width / 2).
                min(new Point(to.getLocation().x + tod.width, to.getLocation().y + tod.height / 2), tod.width / 2).
                getmin();

        e = PointHelper.compMin(s).
                min(new Point(from.getLocation().x + fromd.width / 2, from.getLocation().y), fromd.height / 2).
                min(new Point(from.getLocation().x + fromd.width / 2, from.getLocation().y + fromd.height), fromd.height / 2).
                min(new Point(from.getLocation().x, from.getLocation().y + fromd.height / 2), fromd.width / 2).
                min(new Point(from.getLocation().x + fromd.width, from.getLocation().y + fromd.height / 2), fromd.width / 2).
                getmin();

        shape = new Line2D.Double(s, e);
        g.setColor(connection.getPaint());
        g.setStroke(new BasicStroke(connection.getStroke()));
        g.draw(shape);

        drawEnd(g, connection.type);
    }

    private void drawEnd(Graphics2D g, ConnectionType type) {

        switch (type) {
            case DEPENDENCY:
                drawDependency(g);
                break;
            case GENERALIZATION:
                drawGeneralization(g);
                break;
            case COMPOSITION:
                drawComposition(g);
                break;
            case AGGREGATION:
                drawAggregation(g);
                break;
        }
    }

    private void drawDependency(Graphics2D g) {
        g.setStroke(new BasicStroke(diagramElement.getStroke()));
        double offs = 20 * Math.PI / 180.0;
        double angle = Math.atan2(s.y - e.y, s.x - e.x);
        int[] xs = {e.x + (int) (20 * Math.cos(angle + offs)), e.x,
                e.x + (int) (20 * Math.cos(angle - offs))};
        int[] ys = {e.y + (int) (20 * Math.sin(angle + offs)), e.y,
                e.y + (int) (20 * Math.sin(angle - offs))};
        g.drawPolyline(xs, ys, 3);
    }

    private void drawGeneralization(Graphics2D g) {
        g.setStroke(new BasicStroke(diagramElement.getStroke()));
        double offs = 20 * Math.PI / 180.0;
        double angle = Math.atan2(s.y - e.y, s.x - e.x);
        int[] xs = {e.x + (int) (20 * Math.cos(angle + offs)), e.x,
                e.x + (int) (20 * Math.cos(angle - offs)),
                e.x + (int) (20 * Math.cos(angle + offs))};
        int[] ys = {e.y + (int) (20 * Math.sin(angle + offs)), e.y,
                e.y + (int) (20 * Math.sin(angle - offs)),
                e.y + (int) (20 * Math.sin(angle + offs))};
        g.drawPolyline(xs, ys, 4);
        g.setColor(Color.WHITE);
        g.fillPolygon(xs, ys, 4);
    }

    private void drawComposition(Graphics2D g) {
        g.setStroke(new BasicStroke(diagramElement.getStroke()));
        double offs = 25 * Math.PI / 180.0;
        double angle = Math.atan2(s.y - e.y, s.x - e.x);
        int[] xs = {e.x + (int) (20 * Math.cos(angle + offs)), e.x,
                e.x + (int) (20 * Math.cos(angle - offs)),
                e.x + (int) (20 * Math.cos(angle - offs)) + (int) (20 * Math.cos(angle + offs)),
                e.x + (int) (20 * Math.cos(angle + offs))};
        int[] ys = {e.y + (int) (20 * Math.sin(angle + offs)), e.y,
                e.y + (int) (20 * Math.sin(angle - offs)),
                e.y + (int) (20 * Math.sin(angle - offs)) + (int) (20 * Math.sin(angle + offs)),
                e.y + (int) (20 * Math.sin(angle + offs))};
        g.drawPolyline(xs, ys, 5);
        g.setColor(Color.BLACK);
        g.fillPolygon(xs, ys, 5);
    }

    private void drawAggregation(Graphics2D g) {
        g.setStroke(new BasicStroke(diagramElement.getStroke()));
        double offs = 25 * Math.PI / 180.0;
        double angle = Math.atan2(s.y - e.y, s.x - e.x);
        int[] xs = {e.x + (int) (20 * Math.cos(angle + offs)), e.x,
                e.x + (int) (20 * Math.cos(angle - offs)),
                e.x + (int) (20 * Math.cos(angle - offs)) + (int) (20 * Math.cos(angle + offs)),
                e.x + (int) (20 * Math.cos(angle + offs))};
        int[] ys = {e.y + (int) (20 * Math.sin(angle + offs)), e.y,
                e.y + (int) (20 * Math.sin(angle - offs)),
                e.y + (int) (20 * Math.sin(angle - offs)) + (int) (20 * Math.sin(angle + offs)),
                e.y + (int) (20 * Math.sin(angle + offs))};
        g.drawPolyline(xs, ys, 5);
        g.setColor(Color.WHITE);
        g.fillPolygon(xs, ys, 5);
    }


    @Override
    public void approxSize() {
    }

    @Override
    public DiagramElement elementAt(Point point) {
        Line2D line = (Line2D) this.shape;
        double distance = line.ptLineDist(point);
        if (distance < 1) {
            return this.diagramElement;
        }
        return null;
    }
}
