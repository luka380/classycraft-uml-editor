package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import javax.swing.tree.TreeNode;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.Date;
import java.util.Enumeration;

public class RemoveComponentAction extends AbstractAction {
    public RemoveComponentAction(){
        Icon icon = Utils.getAndScale("/images/trash.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F1, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "Remove");
        putValue(SHORT_DESCRIPTION, "Remove component");
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeImp tree = ApplicationFramework.workingAreaView.getcTreeImp();
        CTreeItem item = tree.getSelectedNode();

        if(item == null || item.getNode() instanceof ProjectExplorer)
        {
            not();
            return;
        }

        //possible memory leak due to not removing sub-children
        CTreeItem parent = (CTreeItem) item.getParent();
        parent.remove(item);

        removeSubChildren(item);

        ((CTreeNodeComposite)parent.getNode()).removeChild(item.getNode());
        tree.view.updateUI();
        tree.view.setSelectionPath(null);
        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);

        MouseEvent er = ApplicationFramework.workingAreaView.controller.mouseEvent;
        if(er == null)
        {
            not();
            return;
        }
        ApplicationFramework.workingAreaView.controller.branch2Tapped(er);
    }

    private void removeSubChildren(CTreeItem bigParent){
        if(bigParent.isLeaf())
            return;

        Enumeration<TreeNode> enumr = bigParent.children();
        while(enumr.hasMoreElements()){
            CTreeItem item = (CTreeItem)enumr.nextElement();
            removeSubChildren(item);
            try{
                item.removeAllChildren();
                ((CTreeNodeComposite)item.getNode()).children.clear();
            }
            catch (Exception e)
            {
                //TO do future update
            }
        }
    }

    private void not(){
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "Akcija nije moguca", new Date()));
    }
}
