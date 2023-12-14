package ClassyCrafT.gui.swing.controller.buttonsSideToolBox;

import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.view.ProjectView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class ZoomActionState extends AbstractCAction {
    public ZoomActionState() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/magnifier.png"));
        putValue(NAME, "Zoom in/out");
        putValue(SHORT_DESCRIPTION, "Zoom in/out");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ProjectView.stateManager.setState(StateManager.States.ZoomState);
    }
}
