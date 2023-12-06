package ClassyCrafT.Patterns.State.States;

import ClassyCrafT.Patterns.State.State;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.Connections.Zavisnost;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.InterClass;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ClassPainters.ClassPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ConnectionPainters.ConnectionPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.ElementPainter;
import ClassyCrafT.gui.swing.DiagramComponent.Painters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.util.Optional;

public class AddConnectionState implements State {

    Zavisnost z = new Zavisnost("veza1");
    ElementPainter tempPainter;
    boolean wasDragged = false;
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        wasDragged = false;
        Optional<ElementPainter> op = diagramView.painters.stream().filter((p)-> p.elementAt(e.getPoint()) != null).findFirst();
        if(!op.isPresent())
            return;
        z = new Zavisnost("veza1");
        z.from = ((InterClassPainter)(op.get())).model;
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {
        if(!wasDragged)
            return;
        Optional<ElementPainter> op = diagramView.painters.stream().filter((p)-> p.elementAt(e.getPoint()) != null).findFirst();
        if(tempPainter != null) {
            diagramView.painters.remove(tempPainter);
            diagramView.repaint();
        }
        if(!op.isPresent())
            return;
        if(op.get() instanceof InterClassPainter) {
            z.to = ((InterClassPainter) (op.get())).model;
            CTreeItem parent = ApplicationFramework.treeModel.getObject().findItemEquivalent(diagramView.diagram);
            ApplicationFramework.treeModel.getObject().insertNodeInto(new CTreeItem(z), parent);
        }
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        if(z.from == null)
            return;

        wasDragged = true;

        if(tempPainter != null)
            diagramView.painters.remove(tempPainter);

        Point point = z.from.getPosition();
        tempPainter = new ElementPainter() {
            @Override
            public void paint(Graphics2D g) {
                g.drawLine(point.x, point.y, e.getX(), e.getY());
            }

            @Override
            public DiagramElement elementAt(Point point) {
                return null;
            }
        };

        diagramView.painters.add(tempPainter);
        diagramView.repaint();
    }
}
