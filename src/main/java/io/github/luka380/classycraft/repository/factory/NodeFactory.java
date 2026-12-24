package io.github.luka380.classycraft.repository.factory;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;

/** Factory method pattern: every kind of tree node has a factory that knows how to make it. */
public abstract class NodeFactory {

    private final String defaultName;

    protected NodeFactory(String defaultName) {
        this.defaultName = defaultName;
    }

    public abstract ClassyNode createNode(String name);

    /** A name that is still free under the given parent, as a proposal for the user. */
    public String suggestName(ClassyNodeComposite parent) {
        return parent.findFreeName(defaultName);
    }
}
