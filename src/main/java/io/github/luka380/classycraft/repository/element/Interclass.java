package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.HashSet;
import java.util.List;

/** A box in the diagram: a class, an interface or an enum. */
public abstract class Interclass extends DiagramElement {

    private static final int FULL_CIRCLE = 360;

    private Visibility visibility = Visibility.PUBLIC;
    private List<String> typeParameters = List.of();
    private Position position;
    private Size size = Size.AUTOMATIC;
    private int rotation;

    protected Interclass(String name, Position position) {
        super(name);
        this.position = position;
    }

    public abstract InterclassType getType();

    /** Checks the members against new type parameters. */
    protected abstract void checkMembers(List<String> newTypeParameters);

    @Override
    public String getKind() {
        return getType().getKind();
    }

    @Override
    protected String checkName(String candidate) {
        return Names.requireTypeName(candidate, getKind());
    }

    @Override
    public String getDisplayName() {
        return typeParameters.isEmpty() ? getName() : getName() + "<" + String.join(", ", typeParameters) + ">";
    }

    public Visibility getVisibility() {
        return visibility;
    }

    /** A class in a file of its own is public or visible in its package; Java knows nothing else. */
    public void setVisibility(Visibility visibility) {
        if (visibility != Visibility.PUBLIC && visibility != Visibility.PACKAGE) {
            throw new ValidationException("The visibility of " + getName() + " can only be public or package.");
        }
        this.visibility = visibility;
        publishChange();
    }

    public List<String> getTypeParameters() {
        return typeParameters;
    }

    public void setTypeParameters(List<String> typeParameters) {
        if (getType() == InterclassType.ENUM && !typeParameters.isEmpty()) {
            throw new ValidationException("An enum cannot have type parameters.");
        }
        Limits.requireAtMost(typeParameters.size(), Limits.TYPE_PARAMETERS, "type parameters");
        List<String> checked = typeParameters.stream()
                .map(p -> Names.requireTypeName(p, "type parameter")).toList();
        if (new HashSet<>(checked).size() < checked.size()) {
            throw new ValidationException("The type parameters need different names.");
        }
        checkMembers(checked);
        this.typeParameters = checked;
        publishChange();
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
        publishChange();
    }

    public Size getSize() {
        return size;
    }

    public void setSize(Size size) {
        this.size = size;
        publishChange();
    }

    /** The rotation around the centre, clockwise, 0 to 359 degrees. */
    public int getRotation() {
        return rotation;
    }

    public void setRotation(int degrees) {
        rotation = Math.floorMod(degrees, FULL_CIRCLE);
        publishChange();
    }

    @Override
    public abstract Interclass copy();

    @Override
    protected List<Object> values() {
        List<Object> all = super.values();
        all.addAll(List.of(visibility, typeParameters, position, size, rotation));
        return all;
    }

    @Override
    protected void copyValues(DiagramElement values) {
        Interclass other = (Interclass) values;
        visibility = other.visibility;
        typeParameters = other.typeParameters;
        position = other.position;
        size = other.size;
        rotation = other.rotation;
    }
}
