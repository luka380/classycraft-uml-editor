package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.gui.swing.controller.Utils;

import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.MutableTreeNode;
import javax.swing.tree.TreeNode;
import java.util.Date;

public class CTreeModel extends DefaultTreeModel {

    public CTreeModel(CTreeItem root) {
        super(root);
    }

    @Override
    public void insertNodeInto(MutableTreeNode newChild, MutableTreeNode parent, int index) {
        CTreeItem parentItem = (CTreeItem)parent;
        CTreeItem childItem = (CTreeItem)newChild;

        CTreeNodeComposite parentNode = (CTreeNodeComposite) parentItem.getNode();
        CTreeNode childNode = childItem.getNode();
        parentNode.addChild(childNode);

        super.insertNodeInto(newChild, parent, index);
    }

    @Override
    public void removeNodeFromParent(MutableTreeNode node) {
        CTreeItem childItem = (CTreeItem)node;
        CTreeItem parentItem = (CTreeItem)childItem.getParent();
        CTreeNodeComposite parentNode = (CTreeNodeComposite) parentItem.getNode();
        CTreeNode childNode = childItem.getNode();
        parentNode.removeChild(childNode);

        super.removeNodeFromParent(node);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void insertNodeInto(CTreeItem newChild, CTreeItem parent){
        insertNodeInto(newChild, parent, parent.getChildCount());
    }

    public void removeNodeFromParent(CTreeItem node) {
        removeNodeFromParent((MutableTreeNode) node);
    }

    public void setName(CTreeItem itemNode, String name){
        itemNode.setName(name);
        itemNode.getNode().setName(name);
        nodeChanged(itemNode);
    }

    public boolean exists(CTreeItem node){
        return ((CTreeItem)root).isNodeDescendant(node);
    }
}
