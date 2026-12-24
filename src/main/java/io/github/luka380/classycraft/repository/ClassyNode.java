package io.github.luka380.classycraft.repository;

import io.github.luka380.classycraft.observer.Publisher;
import java.util.Optional;

/**
 * Composite pattern: anything that can stand in the project tree. Nodes are compared by identity,
 * so two classes that look the same are still two classes.
 */
public abstract class ClassyNode extends Publisher<NodeEvent> {

    private String name;
    private ClassyNodeComposite parent;

    protected ClassyNode(String name) {
        this.name = checkName(name);
    }

    public String getName() {
        return name;
    }

    /** The parent is not asked here whether the name is free; see {@link #requireFreeName}. */
    public void setName(String newName) {
        name = checkName(newName);
        publishChange();
    }

    /** The text for the tree and for messages. */
    public String getDisplayName() {
        return name;
    }

    /** What the user calls this kind of node, for example "package". */
    public abstract String getKind();

    public ClassyNodeComposite getParent() {
        return parent;
    }

    void setParent(ClassyNodeComposite parent) {
        this.parent = parent;
    }

    /** The project this node belongs to, or empty for the explorer and for detached nodes. */
    public Optional<Project> getProject() {
        for (ClassyNode node = this; node != null; node = node.parent) {
            if (node instanceof Project project) {
                return Optional.of(project);
            }
        }
        return Optional.empty();
    }

    public boolean isInside(ClassyNode ancestor) {
        for (ClassyNode node = this; node != null; node = node.parent) {
            if (node == ancestor) {
                return true;
            }
        }
        return false;
    }

    /** Whether two siblings of this kind may not share a name. */
    protected boolean needsUniqueName() {
        return true;
    }

    protected String checkName(String candidate) {
        return Names.requireName(candidate);
    }

    /** Checks a new name completely, as a rename would need it, without changing anything. */
    public String requireFreeName(String candidate) {
        String checked = checkName(candidate);
        if (parent != null && needsUniqueName()) {
            parent.requireNameFree(checked, this);
        }
        return checked;
    }

    protected void publishChange() {
        announce(new NodeEvent(NodeEvent.Type.CHANGED, this, null));
    }

    /** Tells the subscribers of this node and of every node above it. */
    protected void announce(NodeEvent event) {
        publish(event);
        if (parent != null) {
            parent.announce(event);
        }
    }
}
