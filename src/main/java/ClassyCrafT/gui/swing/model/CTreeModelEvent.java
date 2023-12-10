package ClassyCrafT.gui.swing.model;

import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;

public class CTreeModelEvent {
    public CTreeNode affectedNode;
    public CTreeNode affectedParent;
    public Object old;

    public CTreeModelEvent(CTreeNode affectedNode, CTreeNode affectedParent) {
        this.affectedNode = affectedNode;
        this.affectedParent = affectedParent;
    }

    public CTreeModelEvent(CTreeNode affectedNode, CTreeNode affectedParent, Object old) {
        this.affectedNode = affectedNode;
        this.affectedParent = affectedParent;
        this.old = old;
    }
}
