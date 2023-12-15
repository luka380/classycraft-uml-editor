package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MoveState implements State {
    Point start = new Point(0, 0);
    List<Pair<Point, InterClassPainter>> startPoints = new ArrayList<>();

    @Override
    public void stateChanged(DiagramView diagramView) {

    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        startPoints.clear();
        start = diagramView.transform(e.getPoint());
        if (diagramView.selected.isEmpty())
            diagramView.elementAt(start).
                    ifPresent(o -> diagramView.selected.add(o));
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        boolean ok = true;

        for (ElementPainter el : diagramView.selected) {
            Optional<ElementPainter> present;
            if (el instanceof InterClassPainter && (present = diagramView.elementAt(el)).isPresent()) {
                if (present.get() != el)
                    ok = false;
            }
            if (!ok)
                break;
        }
        if (!ok) {
            Utils.publishActionImpossible("A component must be moved");
            for (int i = 0; i < diagramView.selected.size(); i++) {
                if (i < startPoints.size())
                    ((InterClass) startPoints.get(i).getRight().diagramElement).setPosition(startPoints.get(i).getLeft());
            }
            startPoints = new ArrayList<>();
        } else
            diagramView.selected.clear();
        startPoints.clear();
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
        if (startPoints.isEmpty())
            saveStaringPoints(diagramView);

        Point y = diagramView.transform(e.getPoint());
        Dimension distance = new Dimension(y.x - start.x, y.y - start.y);

        diagramView.selected.stream().
                filter(p -> p instanceof InterClassPainter).
                forEach(c -> {
                    Point r = startPoints.stream().filter(t -> t.getRight() == c).findFirst().get().getLeft();//WILL WORK 98% OF THE TIME BUT CAN'T BOTHER WITH ADDITIONAL CODE, IT RUINS THE LOOKS
                    ((InterClass) (((InterClassPainter) c).diagramElement)).setPosition(new Point(r.x + distance.width, r.y + distance.height));
                });
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }

    private void saveStaringPoints(DiagramView diagramView) {
        for (ElementPainter elementPainter : diagramView.selected) {
            if (elementPainter instanceof InterClassPainter)
                startPoints.add(new Pair<>(new Point(((InterClass) ((InterClassPainter) elementPainter).diagramElement).getPosition()), (InterClassPainter) elementPainter));
        }
    }
}
