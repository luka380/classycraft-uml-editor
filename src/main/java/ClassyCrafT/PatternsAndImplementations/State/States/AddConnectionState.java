package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.ComponentFactory;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class AddConnectionState implements State {

    Connection connection;
    ElementPainter tempPainter;
    boolean wasDragged = false;

    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;

        connection = new Connection("", ConnectionType.NOTKNOWN);

        connection.setStroke(2);
        diagramView.elementAt(diagramView.transform(e.getPoint())).
                ifPresent(a -> connection.from = (InterClass) ((AbstractElementPainter) a).diagramElement);
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        if (tempPainter != null) {
            diagramView.painters.remove(tempPainter);
        }
        if (!wasDragged)
            return;

        diagramView.panel.repaint();

        diagramView.elementAt(diagramView.transform(e.getPoint())).ifPresent(a -> connection.to = (InterClass) ((AbstractElementPainter) a).diagramElement);

        ComponentFactory componentFactory = new ComponentFactory();
        Connection connection1 = (Connection) componentFactory.createConnection();

        Connection con = new Connection(connection);
        if (connection1 != null) {
            con.setName(connection1.getName());
            con.type = connection1.type;

            ApplicationFramework.treeModel.getObject().insertNodeInto(con, diagramView.diagram);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
        if (connection.from == null)
            return;

        wasDragged = true;

        if (tempPainter != null)
            diagramView.painters.remove(tempPainter);

        Point point = new Point(connection.from.getPosition().x + connection.from.getSize().width / 2, connection.from.getPosition().y + connection.from.getSize().height / 2);
        Point p = diagramView.transform(e.getPoint());
        tempPainter = new TemporaryPainter(g -> g.drawLine(point.x, point.y, p.x, p.y));

        diagramView.painters.add(tempPainter);
        diagramView.repaint();
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
