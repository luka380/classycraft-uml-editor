package io.github.luka380.classycraft.repository.element;

/** The kinds of boxes in a diagram. */
public enum InterclassType {
    CLASS("class", "Class"),
    INTERFACE("interface", "Interface"),
    ENUM("enum", "Enum");

    private final String kind;
    private final String label;

    InterclassType(String kind, String label) {
        this.kind = kind;
        this.label = label;
    }

    public String getKind() {
        return kind;
    }

    @Override
    public String toString() {
        return label;
    }
}
