package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.Project_Explorer.ProjectExplorer;
import ClassyCrafT.core.ApplicationFramework;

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
        CTreeItem selected = ApplicationFramework.workingAreaView.controller.selected;
        if (selected == null || selected.getNode() == null || selected.getNode() instanceof ProjectExplorer) {
            publishActionImpossible();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new name: ", "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty()) {
            publishActionImpossible();
            return;
        }

        selected.setName(string);
        selected.getNode().setName(string);
        if (ApplicationFramework.workingAreaView.controller.mouseEvent != null)
            ApplicationFramework.workingAreaView.controller.branch2Tapped(ApplicationFramework.workingAreaView.controller.mouseEvent);
        ApplicationFramework.workingAreaView.getcTreeImp().view.updateUI();
    }

}
