package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.Tree.CTreeItem;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.ProjectExplorer;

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
        CTreeNode node = ApplicationFramework.selectedItem.getObject();
        if (node == null || node instanceof ProjectExplorer) {
            publishActionImpossible();
            return;
        }

        if(node instanceof DiagramElement) {
            Utils.publishActionImpossible("Renaming for diagram elements must be done thru Edit button");
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new name: ", "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty()) {
            publishActionImpossible();
            return;
        }

        ApplicationFramework.workingAreaView.treeModel.getObject().setName(node, string);
    }
}
