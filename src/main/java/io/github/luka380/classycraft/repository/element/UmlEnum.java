package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.HashSet;
import java.util.List;

/** An enum with its constants. */
public class UmlEnum extends Interclass {

    private List<String> values = List.of();

    public UmlEnum(String name, Position position) {
        super(name, position);
    }

    @Override
    public InterclassType getType() {
        return InterclassType.ENUM;
    }

    public List<String> getValues() {
        return values;
    }

    public void setValues(List<String> newValues) {
        Limits.requireAtMost(newValues.size(), Limits.MEMBERS, "values in one enum");
        List<String> checked = newValues.stream().map(v -> Names.requireIdentifier(v, "value")).toList();
        if (new HashSet<>(checked).size() < checked.size()) {
            throw new ValidationException("An enum cannot contain the same value twice.");
        }
        values = checked;
        publishChange();
    }

    @Override
    protected void checkMembers(List<String> newTypeParameters) {
        // Intentionally empty: the values of an enum do not depend on type parameters.
    }

    @Override
    public UmlEnum copy() {
        UmlEnum copy = new UmlEnum(getName(), getPosition());
        copy.restore(this);
        return copy;
    }

    @Override
    protected List<Object> values() {
        List<Object> all = super.values();
        all.addAll(List.of(values));
        return all;
    }

    @Override
    protected void copyValues(DiagramElement other) {
        super.copyValues(other);
        values = ((UmlEnum) other).values;
    }
}
