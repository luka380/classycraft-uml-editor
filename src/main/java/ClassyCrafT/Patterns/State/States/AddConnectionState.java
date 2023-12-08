package ClassyCrafT.Patterns.State.States;

import ClassyCrafT.Patterns.State.State;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Connections.Zavisnost;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.InterClassPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.TemporaryPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.Optional;

public class AddConnectionState implements State {

    Zavisnost connection = new Zavisnost("veza1");
    ElementPainter tempPainter;
    boolean wasDragged = false;

    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;
        Optional<ElementPainter> op = diagramView.painters.stream().
                filter((p) -> p.elementAt(e.getPoint()) != null).
                findFirst();

        connection = new Zavisnost("veza1");//TODO INSERT TYPE OF CONNECTION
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
            CTreeItem parent = ApplicationFramework.treeModel.getObject().findItemEquivalent(diagramView.diagram);
            ApplicationFramework.treeModel.getObject().insertNodeInto(new CTreeItem(connection), parent);
        }
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        if (connection.from == null)
            return;

        wasDragged = true;

        if (tempPainter != null)
            diagramView.painters.remove(tempPainter);

        Point point = new Point(connection.from.getPosition().x + connection.from.getSize().width/2, connection.from.getPosition().y + connection.from.getSize().height/2);
        tempPainter = new TemporaryPainter(g-> g.drawLine(point.x, point.y, e.getX(), e.getY()));

        diagramView.painters.add(tempPainter);
        diagramView.repaint();
    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
