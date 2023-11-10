package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Patterns.Factory.MainFactory;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.view.SwitchOptionPane;

import javax.swing.*;
import java.awt.desktop.AppForegroundListener;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;

public class AddComponentAction extends AbstractAction {

    public AddComponentAction(){
        Icon icon = Utils.getAndScale("/images/more.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F2, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Add");
        putValue(SHORT_DESCRIPTION, "Add component");
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeImp tree = ApplicationFramework.workingAreaView.getcTreeImp();
        CTreeItem item = tree.getSelectedNode();

        if(item == null)
            return;

        if(!(item.getNode() instanceof CTreeNodeComposite))
            return;

        CTreeNodeComposite parentc = (CTreeNodeComposite) item.getNode();
        CTreeNode node = getNode(parentc);

        if(node == null)
            return;

        CTreeItem child = new CTreeItem(node);
        parentc.addChild(node);
        item.add(child);
        ApplicationFramework.workingAreaView.getcTreeImp().view.updateUI();
    }

    private CTreeNode getNode(CTreeNodeComposite parent) {

        MainFactory factory = new MainFactory();
        CTreeNode node = null;
        MainFactory.Type y = null;

        if (parent instanceof CPackage) {
            y = SwitchOptionPane.showSwitch(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE));
        } else if (parent instanceof CProject) {
            y = SwitchOptionPane.showSwitch(List.of(MainFactory.Type.DIAGRAM, MainFactory.Type.PACKAGE));
        } else if (parent instanceof CFolder) {
            y = SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT, MainFactory.Type.FILE, MainFactory.Type.FOLDER));
        } else if (parent instanceof ProjectExplorer) {
            y = SwitchOptionPane.showSwitch(List.of(MainFactory.Type.PROJECT, MainFactory.Type.FILE, MainFactory.Type.FOLDER));
        }

        if (y == null)
            return null;

        node = (CTreeNode) factory.getFactory(y).create();

        return node;
    }
}
