package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.List;

/** A connection between two boxes. Its name is an optional label. */
public abstract class Connection extends DiagramElement {

    private Interclass from;
    private Interclass to;
    private List<JavaType> typeArguments = List.of();

    protected Connection(Interclass from, Interclass to) {
        super("");
        this.from = from;
        this.to = to;
    }

    public abstract ConnectionType getType();

    @Override
    public String getKind() {
        return getType().getKind();
    }

    @Override
    protected boolean needsUniqueName() {
        return false;
    }

    @Override
    protected String checkName(String candidate) {
        return Names.requireText(candidate == null ? "" : candidate.strip(), "label", Limits.NAME_LENGTH);
    }

    @Override
    public String getDisplayName() {
        String ends = from.getName() + " → " + to.getName();
        return getName().isEmpty() ? ends : getName() + " (" + ends + ")";
    }

    public Interclass getFrom() {
        return from;
    }

    public Interclass getTo() {
        return to;
    }

    public void setEnds(Interclass newFrom, Interclass newTo) {
        from = newFrom;
        to = newTo;
        publishChange();
    }

    /** What the type parameters of the target stand for, for example {@code Order} in {@code List<Order>}. */
    public List<JavaType> getTypeArguments() {
        return typeArguments;
    }

    public void setTypeArguments(List<JavaType> typeArguments) {
        if (typeArguments.stream().anyMatch(t -> t.wildcard() != JavaType.Wildcard.NONE)) {
            throw new ValidationException("A type argument of a connection cannot be a wildcard.");
        }
        this.typeArguments = List.copyOf(typeArguments);
        publishChange();
    }

    @Override
    public abstract Connection copy();

    @Override
    protected List<Object> values() {
        List<Object> all = super.values();
        all.addAll(List.of(from, to, typeArguments));
        return all;
    }

    @Override
    protected void copyValues(DiagramElement values) {
        Connection other = (Connection) values;
        from = other.from;
        to = other.to;
        typeArguments = other.typeArguments;
    }
}
