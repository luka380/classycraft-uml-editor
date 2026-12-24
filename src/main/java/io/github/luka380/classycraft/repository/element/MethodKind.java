package io.github.luka380.classycraft.repository.element;

import java.util.Locale;

/** The extra modifier of a method. */
public enum MethodKind {
    NORMAL,
    ABSTRACT,
    STATIC,
    DEFAULT;

    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT);
    }
}
