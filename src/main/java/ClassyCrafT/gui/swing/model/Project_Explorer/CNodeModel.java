package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Logger.Message;
import ClassyCrafT.gui.swing.controller.Listeners.CTreeModelListener;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.CTreeModelEvent;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.function.Function;

public class CNodeModel {

    protected List<CTreeModelListener> listeners;
    protected CTreeNodeComposite root;

    public CNodeModel(CTreeNodeComposite node) {
        this.root = node;
        listeners = new ArrayList<>();
    }

    public void insertNodeInto(CTreeNode newChild, CTreeNodeComposite parent) {
        if (search(p -> p.getName().equals(newChild.name) ? p : null) != null) {
            Utils.publishNameAlreadyUsed();
            return;
        }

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

    public void replaceNode(CTreeNode nodeToBeReplaced, CTreeNode replacement) {
        CTreeNodeComposite parent = (CTreeNodeComposite) nodeToBeReplaced.getParent();

        parent.removeChild(nodeToBeReplaced);
        nodeToBeReplaced.removeAllSubscribers();
        fireNodeRemoved(nodeToBeReplaced, parent);

        parent.addChild(replacement);
        fireNodeAdded(replacement, parent);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "Child replaced", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void setName(CTreeNode node, String name) {
        if (search((p) -> p.getName().equals(name) ? p : null) != null) {
            Utils.publishNameAlreadyUsed();
            return;
        }
        String old = node.getName();
        node.setName(name);
        fireNodeValueChanged(node, node.parent, old);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "New name set", new Date());
        Utils.getMessageGenerator().publish(message);
    }

    public void setProjectCreator(CProject node, String name) {
        String old = node.getProjectCreator();
        node.setProjectCreator(name);
        fireNodeValueChanged(node, node.parent, old);

        Message message = Utils.getMessageGenerator().generate(Message.Type.NOTIFICATION, "New project creator set", new Date());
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

    protected void fireNodeValueChanged(CTreeNode node, CTreeNode parentNode, Object old) {
        listeners.forEach(l -> {
            CTreeModelEvent e = new CTreeModelEvent(node, parentNode, old);
            l.nodeValueChanged(e);
            l.treeStructureChanged(e);
        });
    }

    public boolean exists(CTreeNode node) {
        if (node == null)
            return false;
        while (node != null && !node.equals(root))
            node = node.getParent();

        return node != null;
    }

    public CTreeNode search(Function<CTreeNode, CTreeNode> function) {
        return searchP(root, function);
    }

    private CTreeNode searchP(CTreeNode node, Function<CTreeNode, CTreeNode> function) {
        CTreeNode res = function.apply(node);
        if (res != null)
            return res;

        if (node instanceof CTreeNodeComposite)
            for (CTreeNode items : ((CTreeNodeComposite) node).children) {
                CTreeNode tempr = searchP(items, function);
                if (tempr != null)
                    return tempr;
            }
        return null;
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
