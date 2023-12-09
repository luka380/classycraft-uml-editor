package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.gui.swing.controller.Listeners.CTreeModelListener;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.CTreeModelEvent;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CNodeModel {

    volatile protected List<CTreeModelListener> listeners;
    protected CTreeNodeComposite root;

    public CNodeModel(CTreeNodeComposite node) {
        this.root = node;
        listeners = new ArrayList<>();
    }

    public void insertNodeInto(CTreeNode newChild, CTreeNodeComposite parent) {
        parent.addChild(newChild);
        fireNodeAdded(newChild, parent);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child added", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void removeNodeFromParent(CTreeNode node) {
        CTreeNodeComposite parentNode = (CTreeNodeComposite) node.getParent();
        parentNode.removeChild(node);
        node.removeAllSubscribers();
        fireNodeRemoved(node, parentNode);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child removed", new Date());
        Utils.getMessageGenerator().publish(message);
    }


    public void setName(CTreeNode node, String name) {
        node.setName(name);
        fireNodeValueChanged(node, node.parent);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "New name set", new Date());
        Utils.getMessageGenerator().publish(message);
    }


    protected void fireNodeAdded(CTreeNode node, CTreeNodeComposite parentNode) {
        listeners.forEach(l -> {
            CTreeModelEvent e = new CTreeModelEvent(node, parentNode);
            l.nodeAdded(e);
            l.treeStructureChanged(e);
        });
    }

    protected void fireNodeRemoved(CTreeNode node, CTreeNodeComposite parentNode) {
        listeners.forEach(l -> {
            CTreeModelEvent e = new CTreeModelEvent(node, parentNode);
            l.nodeRemoved(e);
            l.treeStructureChanged(e);
        });
    }

    protected void fireNodeValueChanged(CTreeNode node, CTreeNode parentNode) {
        listeners.forEach(l -> {
            CTreeModelEvent e = new CTreeModelEvent(node, parentNode);
            l.nodeValueChanged(e);
            l.treeStructureChanged(e);
        });
    }

    public boolean exists(CTreeNode node) {
        if (node == null)
            return false;
        while (node.parent != null && !node.parent.equals(root))
            node = node.getParent();

        return node.equals(root);
    }

    public void addListener(CTreeModelListener listener) {
        this.listeners.add(listener);
    }

    public void removeListener(CTreeModelListener listener) {
        listeners.remove(listener);
    }

    public CTreeNode getRoot() {
        return root;
    }
}
