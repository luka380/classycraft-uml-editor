package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.ValidationException;
import java.util.List;

/** An interface with methods. */
public class UmlInterface extends Interclass {

    private List<Method> methods = List.of();

    public UmlInterface(String name, Position position) {
        super(name, position);
    }

    @Override
    public InterclassType getType() {
        return InterclassType.INTERFACE;
    }

    public List<Method> getMethods() {
        return methods;
    }

    /** Every method must be public and abstract, default or static. */
    public void setMethods(List<Method> newMethods) {
        for (Method method : newMethods) {
            if (method.getVisibility() != Visibility.PUBLIC) {
                throw new ValidationException("The interface method " + method.getName() + " must be public.");
            }
            if (method.getKind() == MethodKind.NORMAL) {
                throw new ValidationException("The interface method " + method.getName()
                        + " must be abstract, default or static.");
            }
        }
        methods = Members.requireDistinct(newMethods, getTypeParameters());
        publishChange();
    }

    @Override
    protected void checkMembers(List<String> newTypeParameters) {
        Members.requireDistinct(methods, newTypeParameters);
    }

    @Override
    public UmlInterface copy() {
        UmlInterface copy = new UmlInterface(getName(), getPosition());
        copy.restore(this);
        return copy;
    }

    @Override
    protected List<Object> values() {
        List<Object> all = super.values();
        all.addAll(List.of(methods));
        return all;
    }

    @Override
    protected void copyValues(DiagramElement values) {
        super.copyValues(values);
        methods = ((UmlInterface) values).methods;
    }
}
