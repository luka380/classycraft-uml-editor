package io.github.luka380.classycraft.repository.element;

/** The kinds of connections in a diagram. */
public enum ConnectionType {
    AGGREGATION("aggregation", "Aggregation"),
    COMPOSITION("composition", "Composition"),
    DEPENDENCY("dependency", "Dependency"),
    GENERALIZATION("generalization", "Generalization");

    private final String kind;
    private final String label;

    ConnectionType(String kind, String label) {
        this.kind = kind;
        this.label = label;
    }

    public String getKind() {
        return kind;
    }

    /** Aggregation and composition become a field of the class they start from. */
    public boolean isAssociation() {
        return this == AGGREGATION || this == COMPOSITION;
    }

    @Override
    public String toString() {
        return label;
    }
}
