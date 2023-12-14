package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Optional;

public class AddConnectionState implements State {

    Connection connection;
    ElementPainter tempPainter;
    boolean wasDragged = false;

    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;
        Optional<ElementPainter> op = diagramView.painters.stream().
                filter((p) -> p.elementAt(e.getPoint()) != null).
                findFirst();

        connection = new Connection("veza1", ConnectionType.AGGREGATION);//TODO INSERT TYPE OF CONNECTION
        connection.setStroke(2);
        if (!op.isPresent())
            return;
        connection.from = ((InterClassPainter) (op.get())).model;
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {
        if (!wasDragged)
            return;
        Optional<ElementPainter> op = diagramView.painters.stream().filter((p) -> p.elementAt(e.getPoint()) != null).findFirst();
        if (tempPainter != null) {
            diagramView.painters.remove(tempPainter);
            diagramView.repaint();
        }
        if (!op.isPresent())
            return;
        if (op.get() instanceof InterClassPainter) {
            connection.to = ((InterClassPainter) (op.get())).model;
            ApplicationFramework.treeModel.getObject().insertNodeInto(connection, diagramView.diagram);
        }
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        if (connection.from == null)
            return;

        wasDragged = true;

        if (tempPainter != null)
            diagramView.painters.remove(tempPainter);

        Point point = new Point(connection.from.getPosition().x + connection.from.getSize().width / 2, connection.from.getPosition().y + connection.from.getSize().height / 2);
        tempPainter = new TemporaryPainter(g -> g.drawLine(point.x, point.y, e.getX(), e.getY()));

        diagramView.painters.add(tempPainter);
        diagramView.repaint();
    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
