package io.github.luka380.classycraft.repository;

/**
 * What happened in the model.
 *
 * @param source the node that changed; for added and removed children it is their parent
 * @param child  the added or removed child, otherwise {@code null}
 */
public record NodeEvent(Type type, ClassyNode source, ClassyNode child) {

    public enum Type {
        CHILD_ADDED,
        CHILD_REMOVED,
        CHANGED
    }
}
