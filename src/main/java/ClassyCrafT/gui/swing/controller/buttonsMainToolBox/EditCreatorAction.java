package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.Project_Explorer.CProject;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class EditCreatorAction extends AbstractCAction {

    public EditCreatorAction() {

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F7, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/creatoredit.png"));
        putValue(NAME, "Edit creator name");
        putValue(SHORT_DESCRIPTION, "Edit creator name");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeItem selected = ApplicationFramework.workingAreaView.getCTreeImp().getSelectedNode();
        if (selected == null || selected.getNode() == null || !(selected.getNode() instanceof CProject)) {
            publishActionImpossible();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new creator name: old is: " + ((CProject) selected.getNode()).projectCreator, "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty())
            return;

        ((CProject) selected.getNode()).projectCreator = string;
        ApplicationFramework.workingAreaView.treeModel.getObject().nodeChanged(selected);
    }
}
