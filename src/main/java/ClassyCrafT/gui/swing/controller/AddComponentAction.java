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

    private static CTreeItem item = null;
    private static CTreeNodeComposite parent2 = null;

    public AddComponentAction() {
        Icon icon = Utils.getAndScale("/images/more.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Add");
        putValue(SHORT_DESCRIPTION, "Add component");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeImp tree = ApplicationFramework.workingAreaView.getcTreeImp();
        CTreeItem item2 = tree.getSelectedNode();

        if (item2 == null)
        {
            not();
            return;
        }

        if (!(item2.getNode() instanceof CTreeNodeComposite))
        {
            not();
            return;
        }

        CTreeNodeComposite parentc = (CTreeNodeComposite) item2.getNode();
        item = item2;
        parent2 = parentc;

        startGetting(parentc);
    }

    private void startGetting(CTreeNodeComposite parent) {
        if (parent instanceof CPackage) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE), MainFrame.getInstance(), AddComponentAction::get);
        } else if (parent instanceof CProject) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE), MainFrame.getInstance(), AddComponentAction::get);
        } else if (parent instanceof CFolder) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT, MainFactory.Type.FILE, MainFactory.Type.FOLDER), MainFrame.getInstance(), AddComponentAction::get);
        } else if (parent instanceof ProjectExplorer) {
            SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT, MainFactory.Type.FILE, MainFactory.Type.FOLDER), MainFrame.getInstance(), AddComponentAction::get);
        }
    }

    private static void get(MainFactory.Type y) {
        if (y == null)
            return;

        MainFactory factory = new MainFactory();
        CTreeNode node = (CTreeNode) factory.getFactory(y).create();


        if (node == null)
            return;

        CTreeItem child = new CTreeItem(node);
        parent2.addChild(node);
        item.add(child);

        ApplicationFramework.workingAreaView.getcTreeImp().view.updateUI();
        ApplicationFramework.workingAreaView.getcTreeImp().view.expandPath(new TreePath(item.getPath()));
        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child added", new Date());
        Utils.getMessageGenerator().publish(message);

        MouseEvent e = ApplicationFramework.workingAreaView.controller.mouseEvent;
        if(e == null)
            return;
        ApplicationFramework.workingAreaView.controller.branch2Tapped(e);
    }

    private void not(){
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "Akcija nije moguca", new Date()));
    }
}
