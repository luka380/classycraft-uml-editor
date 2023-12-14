package ClassyCrafT.gui.swing.view.DiagramPainters;

import ClassyCrafT.gui.swing.controller.PointHelper;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;

public class ConnectionPainter implements ElementPainter {

    public Connection connection;
    Shape shape;

    public ConnectionPainter(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void paint(Graphics2D g) {
        Point from = connection.from.getPosition();
        Point to = connection.to.getPosition();
        Dimension fromd = connection.from.getSize();
        Dimension tod = connection.to.getSize();

        Point s = PointHelper.compMin(from.getLocation()).
                min(new Point(to.getLocation().x + tod.width / 2, to.getLocation().y)).
                min(new Point(to.getLocation().x + tod.width / 2, to.getLocation().y + tod.height)).
                min(new Point(to.getLocation().x, to.getLocation().y + tod.height / 2)).
                min(new Point(to.getLocation().x + tod.width, to.getLocation().y + tod.height / 2)).
                getmin();

        Point e = PointHelper.compMin(s).
                min(new Point(from.getLocation().x + fromd.width / 2, from.getLocation().y)).
                min(new Point(from.getLocation().x + fromd.width / 2, from.getLocation().y + fromd.height)).
                min(new Point(from.getLocation().x, from.getLocation().y + fromd.height / 2)).
                min(new Point(from.getLocation().x + fromd.width, from.getLocation().y + fromd.height / 2)).
                getmin();

        shape = new Line2D.Double(s, e);
        g.setColor(connection.getPaint());
        g.setStroke(new BasicStroke(connection.getStroke()));
        g.draw(shape);

        drawEnd(g, connection.type);
    }

    private void drawEnd(Graphics2D g, ConnectionType type) {


//        double offs = 20 * Math.PI / 180.0;
//        double angle = Math.atan2(pocetak.y - kraj.y, pocetak.x - kraj.x);
//        int[] xs = { kraj.x + (int) (20 * Math.cos(angle + offs)), kraj.x,
//                kraj.x + (int) (20 * Math.cos(angle - offs)) };
//        int[] ys = {kraj.y + (int) (20 * Math.sin(angle + offs)), kraj.y,
//                kraj.y + (int) (20 * Math.sin(angle - offs)) };
    }

    @Override
    public DiagramElement elementAt(Point point) {
        return shape.contains(point) ? connection : null;
    }

    @Override
    public DiagramElement elementAt(Shape s) {
        if (shape.intersects((Rectangle2D) s))
            return connection;
        return null;
    }

    @Override
    public void approxSize() {

    }
}
