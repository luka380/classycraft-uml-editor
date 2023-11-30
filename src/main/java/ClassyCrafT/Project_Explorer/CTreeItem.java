package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.gui.swing.controller.Utils;
import lombok.Getter;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.MutableTreeNode;
import java.util.Date;

@Getter
public class CTreeItem extends DefaultMutableTreeNode {
    private final CTreeNode node;

    public CTreeItem(CTreeNode node) {
        this.node = node;
    }

    @Override
    public String toString() {
        return node.name;
    }

    public void setName(String name) {
        this.node.name = name;
    }

    @Override
    public void add(MutableTreeNode newChild) {
        super.add(newChild);

        CTreeItem childItem = (CTreeItem) newChild;

        CTreeNode childNode = childItem.getNode();
        ((CTreeNodeComposite) node).addChild(childNode);
    }


    @Override
    public void remove(MutableTreeNode child) {
        super.remove(child);

        CTreeItem childItem = (CTreeItem) child;

        CTreeNode childNode = childItem.getNode();
        ((CTreeNodeComposite) node).removeChild(childNode);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child added", new Date());
        Utils.getMessageGenerator().publish(message);
    }
}