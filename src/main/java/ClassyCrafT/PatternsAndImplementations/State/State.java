package ClassyCrafT.PatternsAndImplementations.State;

import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;

public interface State {

    void stateChanged(DiagramView diagramView);

    void mouseClicked(MouseEvent e, DiagramView diagramView);

    void mouseReleased(MouseEvent e, DiagramView diagramView);

    void mouseDragged(MouseEvent e, DiagramView diagramView);

    void mouseWheelChanged(MouseWheelEvent e, DiagramView diagramView);
}
