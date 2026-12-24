package io.github.luka380.classycraft.repository.element;

/** The target is a part of the class that holds it. */
public class Composition extends Association {

    public Composition(Interclass from, Interclass to, String attributeName) {
        super(from, to, attributeName);
    }

    @Override
    public ConnectionType getType() {
        return ConnectionType.COMPOSITION;
    }

    @Override
    public Composition copy() {
        Composition copy = new Composition(getFrom(), getTo(), getAttributeName());
        copy.restore(this);
        return copy;
    }
}
