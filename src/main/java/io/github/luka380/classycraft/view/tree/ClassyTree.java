package io.github.luka380.classycraft.view.tree;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ProjectExplorer;

/** The project tree on the left. */
public interface ClassyTree {

    /** Builds the tree for a model and keeps it up to date from then on. */
    ClassyTreeView generateTree(ProjectExplorer projectExplorer);

    /** Makes the item for a node, with items for everything below it. */
    ClassyTreeItem createNode(ClassyNode node);

    void addChild(ClassyTreeItem parent, ClassyNode child);

    void select(ClassyNode node);
}
