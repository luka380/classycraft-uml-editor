package io.github.luka380.classycraft.view.tree;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Project;
import javax.swing.tree.DefaultMutableTreeNode;

/** The place of a model node in the Swing tree. */
public class ClassyTreeItem extends DefaultMutableTreeNode {

    private final ClassyNode node;

    ClassyTreeItem(ClassyNode node) {
        this.node = node;
    }

    public ClassyNode getNode() {
        return node;
    }

    /** A project that differs from its file is marked with a star. */
    @Override
    public String toString() {
        return node.getDisplayName() + (node instanceof Project project && project.isChanged() ? " *" : "");
    }
}
