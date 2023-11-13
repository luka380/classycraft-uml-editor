package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Project_Explorer.CProject;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Date;

import static ClassyCrafT.gui.swing.controller.Utils.publishActionImpossible;

public class EditCreatorAction extends AbstractAction {

    public EditCreatorAction() {
        Icon icon = Utils.getAndScale("/images/creatoredit.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F7, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Edit creator name");
        putValue(SHORT_DESCRIPTION, "Edit creator name");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeItem selected = ApplicationFramework.workingAreaView.getcTreeImp().getSelectedNode();
        if (selected == null || selected.getNode() == null || !(selected.getNode() instanceof CProject)) {
            publishActionImpossible();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new creator name: old is: " + ((CProject) selected.getNode()).projectCreator, "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty())
            return;

        ((CProject) selected.getNode()).projectCreator = string;
    }
}
