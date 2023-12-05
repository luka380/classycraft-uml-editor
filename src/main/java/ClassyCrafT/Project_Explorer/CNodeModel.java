package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.gui.swing.controller.Utils;

import javax.swing.tree.MutableTreeNode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CNodeModel extends AbstractPublisher<CTreeNode, Subscriber<CTreeNode>> {
    public CTreeNodeComposite root;
    public CNodeModel(CTreeNodeComposite node) {
        this.root = node;
    }

    public void insertNodeInto(CTreeNode newChild, CTreeNodeComposite parent) {
        parent.addChild(newChild);
        publish(newChild);
    }

    public void removeNodeFromParent(MutableTreeNode node) {
        CTreeItem childItem = (CTreeItem) node;
        CTreeItem parentItem = (CTreeItem) childItem.getParent();
        CTreeNodeComposite parentNode = (CTreeNodeComposite) parentItem.getNode();
        CTreeNode childNode = childItem.getNode();
        parentNode.removeChild(childNode);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void removeNodeFromParent(CTreeItem node) {
        removeNodeFromParent((MutableTreeNode) node);
    }

    public void setName(CTreeItem itemNode, String name) {
        itemNode.setName(name);
        itemNode.getNode().setName(name);
        nodeChanged(itemNode);
    }

    public boolean exists(CTreeItem node) {
        return ((CTreeItem) root).isNodeDescendant(node);
    }

    public CTreeItem findItemEquivalent(CTreeNode node) {
        return search((CTreeItem) root, node);
    }

    public CTreeItem search(CTreeItem item, CTreeNode node) {
        if (item.getNode().equals(node))
            return item;
        List<CTreeItem> l = new ArrayList<>();
        item.children().asIterator().forEachRemaining((p) -> l.add((CTreeItem) p));

        for (CTreeItem items : l) {
            CTreeItem tempr = search(items, node);
            if (tempr != null)
                return tempr;
        }
        return null;
    }
}
