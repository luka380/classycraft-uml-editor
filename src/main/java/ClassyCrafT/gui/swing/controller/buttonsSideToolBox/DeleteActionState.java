package ClassyCrafT.gui.swing.controller.buttonsSideToolBox;

import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.view.ProjectView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class DeleteActionState extends AbstractCAction {

    public DeleteActionState() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F1, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/trash.png"));
        putValue(NAME, "Remove");
        putValue(SHORT_DESCRIPTION, "Remove component");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ProjectView.stateManager.setState(StateManager.States.DeleteState);
    }
}
