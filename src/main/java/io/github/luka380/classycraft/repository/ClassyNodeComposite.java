package io.github.luka380.classycraft.repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/** Composite pattern: a node with children. */
public abstract class ClassyNodeComposite extends ClassyNode {

    private final List<ClassyNode> children = new ArrayList<>();

    protected ClassyNodeComposite(String name) {
        super(name);
    }

    public List<ClassyNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    /** Whether this kind of node may contain the given child. */
    public abstract boolean accepts(ClassyNode child);

    public void addChild(ClassyNode child) {
        addChild(child, children.size());
    }

    public void addChild(ClassyNode child, int index) {
        if (!accepts(child)) {
            throw new ValidationException("The " + getKind() + " " + getName() + " cannot contain the " + child.getKind() + " " + child.getName()
                    + ".");
        }
        if (child.getParent() != null) {
            throw new IllegalStateException(child.getName() + " already has a parent");
        }
        Limits.requireAtMost(children.size() + 1, Limits.CHILDREN, "items in one " + getKind());
        if (child.needsUniqueName()) {
            requireNameFree(child.getName(), child);
        }
        children.add(index, child);
        child.setParent(this);
        announce(new NodeEvent(NodeEvent.Type.CHILD_ADDED, this, child));
    }

    public void removeChild(ClassyNode child) {
        if (!children.remove(child)) {
            throw new IllegalStateException(child.getName() + " is not a child of " + getName());
        }
        child.setParent(null);
        announce(new NodeEvent(NodeEvent.Type.CHILD_REMOVED, this, child));
    }

    /** Names are compared without regard to case, because packages and classes become files. */
    public boolean isNameFree(String name, ClassyNode except) {
        return children.stream()
                .noneMatch(c -> c != except && c.needsUniqueName() && c.getName().equalsIgnoreCase(name));
    }

    public void requireNameFree(String name, ClassyNode except) {
        if (!isNameFree(name, except)) {
            throw new ValidationException("The name \"" + name + "\" is already used in this " + getKind() + ".");
        }
    }

    public String findFreeName(String wish) {
        return findFreeName(wish, Set.of());
    }

    /**
     * Returns the wish itself when it is free, otherwise the wish with the first free number.
     *
     * @param reserved names that will be used soon, although no child has them yet
     */
    public String findFreeName(String wish, Set<String> reserved) {
        String base = wish.replaceFirst("\\d+$", "");
        base = base.isEmpty() ? wish : base;
        String candidate = wish;
        for (int number = 2; !isNameFree(candidate, null) || isReserved(candidate, reserved); number++) {
            String suffix = String.valueOf(number);
            candidate = base.substring(0, Math.min(base.length(), Limits.NAME_LENGTH - suffix.length())) + suffix;
        }
        return candidate;
    }

    private static boolean isReserved(String name, Set<String> reserved) {
        return reserved.stream().anyMatch(name::equalsIgnoreCase);
    }

    /** This node and everything below it, parents first. */
    public Stream<ClassyNode> stream() {
        return Stream.concat(Stream.of(this), children.stream()
                .flatMap(c -> c instanceof ClassyNodeComposite composite ? composite.stream() : Stream.of(c)));
    }
}
