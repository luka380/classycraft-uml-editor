package ClassyCrafT.gui.swing.model;

import ClassyCrafT.Project_Explorer.CTreeNode;

public class CTreeModelEvent {
    public CTreeNode affectedNode;
    public CTreeNode affectedParent;

    public CTreeModelEvent(CTreeNode affectedNode, CTreeNode affectedParent) {
        this.affectedNode = affectedNode;
        this.affectedParent = affectedParent;
    }
}
