package io.github.luka380.classycraft.repository.element;

/** The class at the start uses the target, but does not hold it. */
public class Dependency extends Connection {

    public Dependency(Interclass from, Interclass to) {
        super(from, to);
    }

    @Override
    public ConnectionType getType() {
        return ConnectionType.DEPENDENCY;
    }

    @Override
    public Dependency copy() {
        Dependency copy = new Dependency(getFrom(), getTo());
        copy.restore(this);
        return copy;
    }
}
