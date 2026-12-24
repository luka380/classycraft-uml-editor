package io.github.luka380.classycraft.state;

/** The tools of the diagram toolbar. Each one has a state. */
public enum Tool {
    SELECT("Select", "Select, move and resize elements; drag over empty space for a lasso"),
    MOVE("Move", "Move elements; drag empty space to move the view"),
    EDIT("Edit", "Click an element to edit it"),
    DUPLICATE("Duplicate", "Click an element to duplicate it"),
    DELETE("Delete", "Click an element to delete it"),
    ZOOM("Zoom", "Click or turn the wheel to zoom in; click with Shift to zoom out"),
    CLASS("Class", "Click the diagram to add a class, or drag this button there"),
    INTERFACE("Interface", "Click the diagram to add an interface, or drag this button there"),
    ENUM("Enum", "Click the diagram to add an enum, or drag this button there"),
    AGGREGATION("Aggregation", "Drag from the whole to its part"),
    COMPOSITION("Composition", "Drag from the whole to its part"),
    DEPENDENCY("Dependency", "Drag from the user to what it uses"),
    GENERALIZATION("Generalization", "Drag from the child to its parent");

    private final String label;
    private final String hint;

    Tool(String label, String hint) {
        this.label = label;
        this.hint = hint;
    }

    public String getLabel() {
        return label;
    }

    public String getHint() {
        return hint;
    }
}
