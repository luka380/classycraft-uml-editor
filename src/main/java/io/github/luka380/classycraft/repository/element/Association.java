package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Names;
import java.util.List;

/** A connection that becomes a field: the class it starts from holds objects of the target. */
public abstract class Association extends Connection {

    private String attributeName;
    private Visibility attributeVisibility = Visibility.PRIVATE;
    private Multiplicity multiplicity = Multiplicity.ONE;

    protected Association(Interclass from, Interclass to, String attributeName) {
        super(from, to);
        this.attributeName = Names.requireIdentifier(attributeName, "attribute");
    }

    public String getAttributeName() {
        return attributeName;
    }

    public Visibility getAttributeVisibility() {
        return attributeVisibility;
    }

    public Multiplicity getMultiplicity() {
        return multiplicity;
    }

    public void setAttribute(Visibility visibility, String name, Multiplicity newMultiplicity) {
        attributeName = Names.requireIdentifier(name, "attribute");
        attributeVisibility = visibility;
        multiplicity = newMultiplicity;
        publishChange();
    }

    @Override
    protected List<Object> values() {
        List<Object> all = super.values();
        all.addAll(List.of(attributeName, attributeVisibility, multiplicity));
        return all;
    }

    @Override
    protected void copyValues(DiagramElement values) {
        super.copyValues(values);
        Association other = (Association) values;
        attributeName = other.attributeName;
        attributeVisibility = other.attributeVisibility;
        multiplicity = other.multiplicity;
    }
}
