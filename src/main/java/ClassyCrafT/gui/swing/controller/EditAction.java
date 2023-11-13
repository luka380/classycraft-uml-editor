package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.Project_Explorer.ProjectExplorer;
import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Date;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class EditAction extends AbstractAction {

    public EditAction() {
        Icon icon = Utils.getAndScale("/images/edit.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F6, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Edit");
        putValue(SHORT_DESCRIPTION, "Edit name");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeItem selected = ApplicationFramework.workingAreaView.getcTreeImp().getSelectedNode();
        if (selected == null || selected.getNode() == null || selected.getNode() instanceof ProjectExplorer)
        {
            publishActionImpossible();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new name: ", "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty())
        {
            publishActionImpossible();
            return;
        }

        selected.setName(string);
        selected.getNode().setName(string);
        ApplicationFramework.workingAreaView.getcTreeImp().view.updateUI();
    }

}
