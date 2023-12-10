package ClassyCrafT.gui.swing.controller.buttonsSideToolBox;

import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.view.ProjectView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class AddContentActionState extends AbstractCAction {
    public AddContentActionState() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/more.png"));
        putValue(NAME, "Add Content");
        putValue(SHORT_DESCRIPTION, "Add Content");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ProjectView.stateManager.setState(StateManager.States.ContentState);
    }
}
