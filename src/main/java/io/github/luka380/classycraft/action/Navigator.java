package io.github.luka380.classycraft.action;

import io.github.luka380.classycraft.repository.ClassyNode;

/** Brings a node into view. The window implements it. */
public interface Navigator {

    /** Selects the node in the tree. */
    void select(ClassyNode node);

    /** Selects the node and opens its project, package or diagram on the right. */
    void open(ClassyNode node);
}
