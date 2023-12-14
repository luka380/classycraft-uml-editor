package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

public class MoveState implements State {
    Point start;
    List<Pair<Point, InterClassPainter>> startPoints;

    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {
        startPoints = new ArrayList<>();
        start = e.getPoint();
    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {
        boolean ok = true;
        for (ElementPainter el : diagramView.selected) {
            if (el instanceof InterClassPainter) {
                for(ElementPainter er : diagramView.painters)
                {
                    if(er != el && er.elementAt(((InterClassPainter) el).shape)!=null)
                    {
                        ok = false;
                        break;
                    }
                }
            }
            if(!ok)
                break;
        }
        if (!ok) {
            Utils.publishActionImpossible();
            for (int i = 0; i < diagramView.selected.size(); i++) {
                startPoints.get(i).getRight().model.setPosition(startPoints.get(i).getLeft());
            }
            startPoints = new ArrayList<>();
        }
        startPoints.clear();
        diagramView.reval();
        diagramView.panel.repaint();
    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {
        if (startPoints.isEmpty()) {
            for (ElementPainter elementPainter : diagramView.selected) {
                if(elementPainter instanceof InterClassPainter)
                    startPoints.add(new Pair<>(new Point(((InterClassPainter) elementPainter).model.getPosition()), (InterClassPainter) elementPainter));
            }
        }

        Dimension distance = new Dimension(e.getX() - start.x, e.getY() - start.y);

        diagramView.selected.stream().
                filter(p -> p instanceof InterClassPainter).
                forEach(c -> {
                    Point r = startPoints.stream().filter(t -> t.getRight() == c).findFirst().get().getLeft();
                    ((InterClassPainter) c).model.getPosition().x = r.x + distance.width;
                    ((InterClassPainter) c).model.getPosition().y = r.y + distance.height;
                });
        diagramView.reval();
        diagramView.panel.repaint();
    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }
}
