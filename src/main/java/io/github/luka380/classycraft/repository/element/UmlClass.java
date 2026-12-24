package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.ValidationException;
import java.util.List;
import java.util.stream.Stream;

/** A class with attributes, constructors and methods. */
public class UmlClass extends Interclass {

    private boolean abstractClass;
    private List<Attribute> attributes = List.of();
    private List<Constructor> constructors = List.of();
    private List<Method> methods = List.of();

    public UmlClass(String name, Position position) {
        super(name, position);
    }

    @Override
    public InterclassType getType() {
        return InterclassType.CLASS;
    }

    public boolean isAbstractClass() {
        return abstractClass;
    }

    public List<Attribute> getAttributes() {
        return attributes;
    }

    public List<Constructor> getConstructors() {
        return constructors;
    }

    public List<Method> getMethods() {
        return methods;
    }

    /** All members in the order in which they are drawn. */
    public List<ClassContent> getContents() {
        return Stream.<List<? extends ClassContent>>of(attributes, constructors, methods)
                .<ClassContent>flatMap(List::stream).toList();
    }

    /** Sets everything that must fit together at once. */
    public void setMembers(boolean isAbstract, List<Attribute> newAttributes, List<Constructor> newConstructors,
                           List<Method> newMethods) {
        for (Method method : newMethods) {
            checkMethod(method, isAbstract);
        }
        List<Attribute> checkedAttributes = Members.requireDistinct(newAttributes, getTypeParameters());
        List<Constructor> checkedConstructors = Members.requireDistinct(newConstructors, getTypeParameters());
        methods = Members.requireDistinct(newMethods, getTypeParameters());
        attributes = checkedAttributes;
        constructors = checkedConstructors;
        abstractClass = isAbstract;
        publishChange();
    }

    private static void checkMethod(Method method, boolean inAbstractClass) {
        if (method.getKind() == MethodKind.DEFAULT) {
            throw new ValidationException("Only an interface can have the default method " + method.getName() + ".");
        }
        if (method.isAbstract() && !inAbstractClass) {
            throw new ValidationException("The class must be abstract, because the method "
                    + method.getName() + " is abstract.");
        }
        if (method.isAbstract() && method.getVisibility() == Visibility.PRIVATE) {
            throw new ValidationException("The abstract method " + method.getName() + " cannot be private.");
        }
    }

    @Override
    protected void checkMembers(List<String> newTypeParameters) {
        Members.requireDistinct(constructors, newTypeParameters);
        Members.requireDistinct(methods, newTypeParameters);
    }

    @Override
    public UmlClass copy() {
        UmlClass copy = new UmlClass(getName(), getPosition());
        copy.restore(this);
        return copy;
    }

    @Override
    protected List<Object> values() {
        List<Object> all = super.values();
        all.addAll(List.of(abstractClass, attributes, constructors, methods));
        return all;
    }

    @Override
    protected void copyValues(DiagramElement values) {
        super.copyValues(values);
        UmlClass other = (UmlClass) values;
        abstractClass = other.abstractClass;
        attributes = other.attributes;
        constructors = other.constructors;
        methods = other.methods;
    }
}
