package ClassyCrafT.gui.swing.controller.buttonsSideToolBox;

import ClassyCrafT.PatternsAndImplementations.State.StateManager;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.view.ProjectView;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class SelectActionState extends AbstractCAction {

    public SelectActionState() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F6, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/selection.png"));
        putValue(NAME, "Lasso selection");
        putValue(SHORT_DESCRIPTION, "Lasso selection");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ProjectView.stateManager.setState(StateManager.States.SelectionState);
    }
}
