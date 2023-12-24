package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.ComponentFactory;
import ClassyCrafT.PatternsAndImplementations.CommandPattern.AddComponentCommand;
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
    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        connection = new Connection("", ConnectionType.NOTKNOWN);

        connection.setStroke(2);
        diagramView.elementAt(e.getPoint()).
                ifPresent(a -> connection.from = (InterClass) ((AbstractElementPainter) a).diagramElement);
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        if(connection.from != null)
            return;

        diagramView.elementAt(e.getPoint()).ifPresent(a -> connection.to = (InterClass) ((AbstractElementPainter) a).diagramElement);

        ComponentFactory componentFactory = new ComponentFactory();
        Connection connection1 = (Connection) componentFactory.createConnection();

        Connection con = new Connection(connection);
        if (connection1 != null) {
            con.setName(connection1.getName());
            con.type = connection1.type;

            AddComponentCommand addComponentCommand = new AddComponentCommand(diagramView, con);
            diagramView.commandManager.addCommand(addComponentCommand);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
        if (connection.from == null)
            return;

        Point point = new Point(connection.from.getPosition().x + connection.from.getSize().width / 2, connection.from.getPosition().y + connection.from.getSize().height / 2);
        diagramView.temporaryPainter.setObject(new TemporaryPainter(g -> g.drawLine(point.x, point.y, e.getX(), e.getY())));
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
