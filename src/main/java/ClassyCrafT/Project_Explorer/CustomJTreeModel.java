package ClassyCrafT.Project_Explorer;

import javax.swing.event.EventListenerList;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.tree.TreePath;

public class CustomJTreeModel extends CustomJTreeNode {

    protected EventListenerList listenerList = new EventListenerList();
    private CustomJTreeNode root;

    public CustomJTreeModel(CustomJTreeNode node) {
        super();
        this.root = node;
    }

    @Override
    public Object getRoot() {
        return root;
    }

    public void setRoot(CustomJTreeNode root) {
        Object oldRoot = this.root;
        this.root = root;
        if (root == null && oldRoot != null) {
            fireTreeStructureChanged(this, null);
        } else {
            nodeStructureChanged(root);
        }
    }

    private void fireTreeStructureChanged(Object source, TreePath path) {

        Object[] listeners = listenerList.getListenerList();
        TreeModelEvent e = null;


        for (int i = listeners.length - 2; i >= 0; i -= 2) {
            if (listeners[i] == TreeModelListener.class) {
                if (e == null)
                    e = new TreeModelEvent(source, path);
                ((TreeModelListener) listeners[i + 1]).treeStructureChanged(e);
            }
        }
    }

    public void nodeStructureChanged(CustomJTreeNode node) {
        if (node != null) {
            fireTreeStructureChanged(this, getPathToRoot(node), null, null);
        }
    }

    public CustomJTreeNode[] getPathToRoot(CustomJTreeNode aNode) {
        return getPathToRoot(aNode, 0);
    }

    protected CustomJTreeNode[] getPathToRoot(CustomJTreeNode aNode, int depth) {
        CustomJTreeNode[] retNodes;

        if (aNode == null) {
            if (depth == 0)
                return null;
            else
                retNodes = new CustomJTreeNode[depth];
        } else {
            depth++;
            if (aNode == root)
                retNodes = new CustomJTreeNode[depth];
            else
                retNodes = getPathToRoot(aNode.getParent(), depth);
            retNodes[retNodes.length - depth] = aNode;
        }
        return retNodes;
    }

    protected void fireTreeStructureChanged(Object source, Object[] path, int[] childIndices, Object[] children) {

        Object[] listeners = listenerList.getListenerList();
        TreeModelEvent e = null;

        for (int i = listeners.length - 2; i >= 0; i -= 2) {
            if (listeners[i] == TreeModelListener.class) {

                if (e == null)
                    e = new TreeModelEvent(source, path,
                            childIndices, children);
                ((TreeModelListener) listeners[i + 1]).treeStructureChanged(e);
            }
        }
    }
}
