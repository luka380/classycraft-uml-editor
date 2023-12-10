package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.model.Project_Explorer.CProject;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;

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
        CTreeNode node = ApplicationFramework.selectedItem.getObject();
        if (!(node instanceof CProject)) {
            publishActionImpossible();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new creator name: old is: " + (((CProject) node).getProjectCreator()), "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty())
            return;

        ApplicationFramework.workingAreaView.treeModel.getObject().setProjectCreator((CProject) node, string);
    }
}
