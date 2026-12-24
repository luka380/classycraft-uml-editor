package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** A parameter of a method or constructor. */
public record Parameter(String name, JavaType type) {

    public Parameter {
        name = Names.requireIdentifier(name, "parameter");
    }

    static List<Parameter> check(List<Parameter> parameters) {
        Limits.requireAtMost(parameters.size(), Limits.PARAMETERS, "parameters");
        Set<String> names = new HashSet<>();
        for (Parameter parameter : parameters) {
            if (!names.add(parameter.name)) {
                throw new ValidationException("There are two parameters named \"" + parameter.name + "\".");
            }
        }
        return List.copyOf(parameters);
    }

    static String join(List<Parameter> parameters) {
        return parameters.stream().map(Parameter::toString).collect(Collectors.joining(", ", "(", ")"));
    }

    @Override
    public String toString() {
        return name + ": " + type;
    }
}
