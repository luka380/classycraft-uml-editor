package ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.Connection;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;

import java.awt.*;

public class ConnectionPainter implements ElementPainter {

    protected Connection connection;

    public ConnectionPainter(Connection connection) {
        this.connection = connection;
    }

    @Override
    public void paint(Graphics2D g) {

    }

    @Override
    public DiagramElement elementAt(Point point) {
        return null;
    }
}
