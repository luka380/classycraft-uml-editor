package ClassyCrafT.Project_Explorer;

import lombok.Getter;

import javax.swing.tree.DefaultMutableTreeNode;

@Getter
public class CTreeItem extends DefaultMutableTreeNode {
    private CTreeNode node;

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
}