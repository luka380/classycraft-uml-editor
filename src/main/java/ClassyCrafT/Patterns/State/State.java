package ClassyCrafT.Patterns.State;

import java.awt.event.MouseEvent;

public interface State {

    void MouseClicked(MouseEvent e);

    void MouseReleased(MouseEvent e);

    void MouseDragged(MouseEvent e);
}
