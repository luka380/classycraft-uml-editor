package io.github.luka380.classycraft.repository.element;

/** The target can live without the class that holds it. */
public class Aggregation extends Association {

    public Aggregation(Interclass from, Interclass to, String attributeName) {
        super(from, to, attributeName);
    }

    @Override
    public ConnectionType getType() {
        return ConnectionType.AGGREGATION;
    }

    @Override
    public Aggregation copy() {
        Aggregation copy = new Aggregation(getFrom(), getTo(), getAttributeName());
        copy.restore(this);
        return copy;
    }
}
