package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** The rule that a class does not contain the same member twice. */
final class Members {

    private Members() {
    }

    static <T extends ClassContent> List<T> requireDistinct(List<T> members, List<String> typeParameters) {
        Limits.requireAtMost(members.size(), Limits.MEMBERS, "members in one class");
        Set<String> seen = new HashSet<>();
        for (ClassContent member : members) {
            if (!seen.add(key(member, typeParameters))) {
                throw new ValidationException("The member \"" + member + "\" already exists. Two attributes need "
                        + "different names; two methods or constructors need different names or parameter types.");
            }
        }
        return List.copyOf(members);
    }

    private static String key(ClassContent member, List<String> typeParameters) {
        return switch (member) {
            case Attribute attribute -> attribute.getName();
            case Constructor constructor -> erase(constructor.getParameters(), typeParameters);
            case Method method -> method.getName() + erase(method.getParameters(), typeParameters);
        };
    }

    /** Java tells overloads apart without looking at type arguments, so they are left out here. */
    private static String erase(List<Parameter> parameters, List<String> typeParameters) {
        return parameters.stream().map(Parameter::type)
                .map(t -> (typeParameters.contains(t.name()) ? "Object" : t.name()) + "[]".repeat(t.dimensions()))
                .collect(Collectors.joining(",", "(", ")"));
    }
}
