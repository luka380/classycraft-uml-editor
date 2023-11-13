package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.view.MainFrame;
import ClassyCrafT.gui.swing.view.SwitchOptionPane;

import javax.swing.*;
import javax.swing.tree.TreePath;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.List;

public class AddComponentAction extends AbstractAction {

    public AddComponentAction() {
        Icon icon = Utils.getAndScale("/images/more.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Add");
        putValue(SHORT_DESCRIPTION, "Add component");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ApplicationFramework.workingAreaView.controller.addAction(e);
    }
}
