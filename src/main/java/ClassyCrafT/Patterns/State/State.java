package ClassyCrafT.Patterns.State;

import ClassyCrafT.gui.swing.view.DiagramView;

import java.awt.event.MouseEvent;

public interface State {

    void MouseClicked(MouseEvent e, DiagramView diagramView);

    void MouseReleased(MouseEvent e, DiagramView diagramView);

    void MouseDragged(MouseEvent e, DiagramView diagramView);

    default void nextState() {

    }

    default void previousState() {

    }
}
