package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.CommandPattern.MoveComponentCommand;
import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.DiagramPainters.AbstractElementPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ClassPainters.InterClassPainter;
import ClassyCrafT.gui.swing.view.DiagramPainters.ElementPainter;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the state of the move operation in a diagram view.
 */
public class MoveState implements State {
    Point start = new Point(0, 0);
    Point end = new Point(0, 0);
    List<Pair<Point, InterClassPainter>> startPoints = new ArrayList<>();

    @Override
    public void stateChanged(DiagramView diagramView) {
        saveStaringPoints(diagramView);
        mouseReleased(null, diagramView);
    }

    @Override
    public void mouseClicked(MouseEvent e, DiagramView diagramView) {
        start = e.getPoint();
        end = e.getPoint();
        if (diagramView.selected.isEmpty())
            diagramView.elementAt(start).ifPresent(diagramView.selected::add);
        saveStaringPoints(diagramView);
    }

    @Override
    public void mouseReleased(MouseEvent e, DiagramView diagramView) {
        boolean collides = startPoints.stream().map(Pair::getRight).map(q -> diagramView.elementAt(q).isPresent()).reduce(false, (st1, st2) -> st1 || st2);

        if (collides) {
            Utils.publishActionImpossible("A component must be moved");
            startPoints.forEach(p -> ((InterClass) p.getRight().diagramElement).setPosition(p.getLeft()));
        } else {
            diagramView.selected.clear();
            MoveComponentCommand command = new MoveComponentCommand(diagramView, startPoints, new Dimension(end.x - start.x, end.y - start.y));
            diagramView.commandManager.addCommand(command);
        }
        startPoints.clear();
    }

    @Override
    public void mouseDragged(MouseEvent e, DiagramView diagramView) {
        end = e.getPoint();
        Dimension distance = new Dimension(e.getX() - start.x, e.getY() - start.y);
        startPoints.forEach(p -> ((InterClass) p.getRight().diagramElement).setPosition(new Point(p.getLeft().x + distance.width, p.getLeft().y + distance.height)));
    }

    @Override
    public void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {

    }

    private void saveStaringPoints(DiagramView diagramView) {
        startPoints.clear();
        for (ElementPainter elementPainter : diagramView.selected) {
            if (elementPainter instanceof InterClassPainter)
                startPoints.add(new Pair<>(new Point(((InterClass) ((InterClassPainter) elementPainter).diagramElement).getPosition()), (InterClassPainter) elementPainter));
        }
    }
}
