package io.github.luka380.classycraft.repository.element;

import java.util.List;

/** A constructor. It has no name of its own, because it always carries the name of its class. */
public final class Constructor extends ClassContent {

    private final List<Parameter> parameters;

    public Constructor(Visibility visibility, List<Parameter> parameters) {
        super(visibility);
        this.parameters = Parameter.check(parameters);
    }

    public List<Parameter> getParameters() {
        return parameters;
    }

    @Override
    public String toString() {
        return getVisibility().getSymbol() + " «create» " + Parameter.join(parameters);
    }
}
