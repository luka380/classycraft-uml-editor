package ClassyCrafT.gui.swing.Tree;

import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import lombok.Getter;

import javax.swing.tree.DefaultMutableTreeNode;

@Getter
public class CTreeItem extends DefaultMutableTreeNode {
    private final CTreeNode node;

    public CTreeItem(CTreeNode node) {
        this.node = node;
    }

    @Override
    public String toString() {
        return node.getName();
    }

    public void setName(String name) {
        this.node.setName(name);
    }
}