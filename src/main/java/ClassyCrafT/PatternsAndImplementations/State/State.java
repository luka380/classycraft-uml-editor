package ClassyCrafT.PatternsAndImplementations.State;

import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public interface State {

    void MouseClicked(MouseEvent e, DiagramView diagramView);

    void MouseReleased(MouseEvent e, DiagramView diagramView);

    void MouseDragged(MouseEvent e, DiagramView diagramView);

    void MouseWheelChanged(MouseWheelEvent e, DiagramView diagramView);
}
