package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Names;

/** A field of a class. */
public final class Attribute extends ClassContent {

    private final String name;
    private final JavaType type;
    private final boolean isStatic;

    public Attribute(Visibility visibility, String name, JavaType type, boolean isStatic) {
        super(visibility);
        this.name = Names.requireIdentifier(name, "attribute");
        this.type = type;
        this.isStatic = isStatic;
    }

    public String getName() {
        return name;
    }

    public JavaType getType() {
        return type;
    }

    @Override
    public boolean isStatic() {
        return isStatic;
    }

    @Override
    public String toString() {
        return getVisibility().getSymbol() + " " + name + ": " + type;
    }
}
