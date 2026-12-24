package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Names;
import java.util.List;

/** A method of a class or interface. */
public final class Method extends ClassContent {

    private final String name;
    private final JavaType returnType;
    private final MethodKind kind;
    private final List<Parameter> parameters;

    public Method(Visibility visibility, String name, JavaType returnType, MethodKind kind,
                  List<Parameter> parameters) {
        super(visibility);
        this.name = Names.requireIdentifier(name, "method");
        this.returnType = returnType;
        this.kind = kind;
        this.parameters = Parameter.check(parameters);
    }

    public String getName() {
        return name;
    }

    public JavaType getReturnType() {
        return returnType;
    }

    public MethodKind getKind() {
        return kind;
    }

    public List<Parameter> getParameters() {
        return parameters;
    }

    @Override
    public boolean isStatic() {
        return kind == MethodKind.STATIC;
    }

    @Override
    public boolean isAbstract() {
        return kind == MethodKind.ABSTRACT;
    }

    @Override
    public String toString() {
        return getVisibility().getSymbol() + " " + name + Parameter.join(parameters) + ": " + returnType;
    }
}
