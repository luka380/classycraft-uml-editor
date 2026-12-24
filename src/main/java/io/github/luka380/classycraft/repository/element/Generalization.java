package io.github.luka380.classycraft.repository.element;

/** The class at the start extends or implements the target. */
public class Generalization extends Connection {

    public Generalization(Interclass from, Interclass to) {
        super(from, to);
    }

    @Override
    public ConnectionType getType() {
        return ConnectionType.GENERALIZATION;
    }

    @Override
    public Generalization copy() {
        Generalization copy = new Generalization(getFrom(), getTo());
        copy.restore(this);
        return copy;
    }
}
