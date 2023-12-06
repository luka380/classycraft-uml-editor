package ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.Connection;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.controller.PointHelper;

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
        Dimension fromd = connection.to.getSize();
        Dimension tod = connection.to.getSize();

        Point s = PointHelper.compMin(from.getLocation()).
                min(new Point(to.getLocation().x + tod.width / 2, to.getLocation().y)).
                min(new Point(to.getLocation().x + tod.width / 2, to.getLocation().y + tod.height)).
                min(new Point(to.getLocation().x, to.getLocation().y + tod.height / 2)).
                min(new Point(to.getLocation().x + tod.width, to.getLocation().y + tod.height / 2)).
                getmin();

        Point e = PointHelper.compMin(to.getLocation()).
                min(new Point(from.getLocation().x + fromd.width / 2, from.getLocation().y)).
                min(new Point(from.getLocation().x + fromd.width / 2, from.getLocation().y + fromd.height)).
                min(new Point(from.getLocation().x, from.getLocation().y + fromd.height / 2)).
                min(new Point(from.getLocation().x + fromd.width, from.getLocation().y + fromd.height / 2)).
                getmin();

        Line2D line = new Line2D.Double(s, e);
        shape = line;
        g.draw(shape);
    }

    @Override
    public DiagramElement elementAt(Point point) {
        return shape.contains(point) ? connection : null;
    }

    @Override
    public DiagramElement elementAt(Shape s) {
        if(shape.intersects((Rectangle2D) s))
            return connection;
        return null;
    }
}
