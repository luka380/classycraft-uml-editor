package ClassyCrafT.gui.swing.controller.buttonsSideToolBox;

import ClassyCrafT.Patterns.State.StateManager;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.view.ProjectView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class AddConnectionState extends AbstractCAction {

    public AddConnectionState() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/more.png.png"));
        putValue(NAME, "Add Connection");
        putValue(SHORT_DESCRIPTION, "Add Connection");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ProjectView.stateManager.setState(StateManager.States.ConnectionState);
    }
}
