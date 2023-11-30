package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.Project_Explorer.ProjectExplorer;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class EditAction extends AbstractCAction {

    public EditAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F6, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/edit.png"));
        putValue(NAME, "Edit");
        putValue(SHORT_DESCRIPTION, "Edit name");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeItem selected = ApplicationFramework.workingAreaView.getCTreeImp().getSelectedNode();
        if (selected == null || selected.getNode() == null || selected.getNode() instanceof ProjectExplorer) {
            publishActionImpossible();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new name: ", "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty()) {
            publishActionImpossible();
            return;
        }

        ApplicationFramework.workingAreaView.treeModel.getObject().setName(selected, string);
    }

}
