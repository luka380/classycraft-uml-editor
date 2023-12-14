package ClassyCrafT.PatternsAndImplementations.State.States;

import ClassyCrafT.PatternsAndImplementations.State.State;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public class ZoomState implements State {
    @Override
    public void MouseClicked(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseReleased(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseDragged(MouseEvent e, DiagramView diagramView) {

    }

    @Override
    public void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView) {
        Point old = diagramView.scale;
        Point newP = new Point(old.x - e.getUnitsToScroll(), old.y - e.getUnitsToScroll());
        if(newP.x > 25 && newP.y > 25 && newP.x < 200 && newP.y < 200) {
            diagramView.scale.setLocation(newP);
            diagramView.repaint();
        }
        else Utils.publishActionImpossible();
    }
}
