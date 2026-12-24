package io.github.luka380.classycraft.repository.element;

/** A member of a class or interface. Members never change; an edit puts a new one in their place. */
public abstract sealed class ClassContent permits Attribute, Constructor, Method {

    private final Visibility visibility;

    protected ClassContent(Visibility visibility) {
        this.visibility = visibility;
    }

    public Visibility getVisibility() {
        return visibility;
    }

    public boolean isStatic() {
        return false;
    }

    public boolean isAbstract() {
        return false;
    }

    @Override
    public final boolean equals(Object other) {
        return other instanceof ClassContent member && getClass() == member.getClass()
                && toString().equals(member.toString())
                && isStatic() == member.isStatic() && isAbstract() == member.isAbstract();
    }

    @Override
    public final int hashCode() {
        return toString().hashCode();
    }

    /** The member in UML notation, for example {@code + size(): int}. */
    @Override
    public abstract String toString();
}
