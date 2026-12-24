package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Names;
import java.util.ArrayList;
import java.util.List;

/**
 * Anything drawn in a diagram.
 *
 * <p>An element keeps its identity while it is edited: the editor changes a {@link #copy()} and the
 * element then takes over the values with {@link #restore}. Connections can therefore hold on to
 * their elements, whatever is edited, undone or redone.
 */
public abstract class DiagramElement extends ClassyNode {

    private String description = "";
    private ElementStyle style = ElementStyle.DEFAULT;

    protected DiagramElement(String name) {
        super(name);
    }

    /** The diagram that contains this element, or {@code null} while it is in none. */
    public Diagram getDiagram() {
        return (Diagram) getParent();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = Names.requireDescription(description);
        publishChange();
    }

    public ElementStyle getStyle() {
        return style;
    }

    public void setStyle(ElementStyle style) {
        this.style = style;
        publishChange();
    }

    /** A new element with the same values, outside of any diagram. */
    public abstract DiagramElement copy();

    /** Takes over all values of another element of the same class and announces one change. */
    public final void restore(DiagramElement values) {
        if (values.getClass() != getClass()) {
            throw new IllegalArgumentException("Cannot turn a " + getKind() + " into a " + values.getKind());
        }
        description = values.getDescription();
        style = values.getStyle();
        copyValues(values);
        setName(values.getName());
    }

    /** Whether the other element differs in nothing but its identity. */
    public final boolean hasSameValues(DiagramElement other) {
        return getClass() == other.getClass() && values().equals(other.values());
    }

    /** All values that {@link #restore} takes over. A subclass adds its own. */
    protected List<Object> values() {
        return new ArrayList<>(List.of(getName(), description, style));
    }

    /** Copies the values that a subclass adds, without announcing anything. */
    protected abstract void copyValues(DiagramElement values);
}
