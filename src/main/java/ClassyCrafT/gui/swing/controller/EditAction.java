package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.Project_Explorer.ProjectExplorer;
import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Date;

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
        if (selected == null)
        {
            not();
            return;
        }

        if (selected.getNode() == null)
        {
            not();
            return;
        }

        if (selected.getNode() instanceof ProjectExplorer)
        {
            not();
            return;
        }

        String string = JOptionPane.showInputDialog(null, "Please enter new name: ", "Rename", JOptionPane.QUESTION_MESSAGE);
        if (string == null || string.isEmpty())
        {
            not();
            return;
        }

        selected.setName(string);
        selected.getNode().setName(string);
        ApplicationFramework.workingAreaView.getcTreeImp().view.updateUI();
    }

    private void not(){
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "Akcija nije moguca", new Date()));
    }
}
