package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.stream.Collectors;

/**
 * Finds out which class a type name in a diagram means and replaces it by its full name. Type
 * parameters keep their simple name, so a resolved name without a dot is always a type parameter.
 */
final class TypeResolver {

    /** A name that cannot be used, with the reason. */
    static final class UnknownTypeException extends Exception {

        UnknownTypeException(String message) {
            super(message);
        }
    }

    private final Map<Diagram, String> packages;
    private final Map<String, Interclass> byFullName = new HashMap<>();
    private final Map<Interclass, String> fullNames = new HashMap<>();

    TypeResolver(Map<Diagram, String> packages) {
        this.packages = packages;
        packages.forEach((diagram, packageName) -> diagram.getInterclasses().forEach(i -> {
            byFullName.put(packageName + "." + i.getName(), i);
            fullNames.put(i, packageName + "." + i.getName());
        }));
    }

    String packageOf(Interclass interclass) {
        return packages.get(interclass.getDiagram());
    }

    String fullNameOf(Interclass interclass) {
        return fullNames.get(interclass);
    }

    /** The class of the project with this full name, if it is one. */
    Optional<Interclass> find(String fullName) {
        return Optional.ofNullable(byFullName.get(fullName));
    }

    /** @param user the class in whose code the type is written */
    JavaType resolve(JavaType type, Interclass user, boolean inStaticMember) throws UnknownTypeException {
        if (type.isBuiltIn()) {
            return type;
        }
        String fullName = resolveName(type.name(), user, inStaticMember);
        checkArguments(type, fullName);
        List<JavaType> arguments = new ArrayList<>();
        for (JavaType argument : type.arguments()) {
            arguments.add(resolve(argument, user, inStaticMember));
        }
        return new JavaType(type.wildcard(), fullName, arguments, type.dimensions());
    }

    private String resolveName(String name, Interclass user, boolean inStaticMember) throws UnknownTypeException {
        if (name.contains(".")) {
            if (byFullName.containsKey(name)) {
                return requireVisible(name, user);
            }
            if (JdkTypes.exists(name)) {
                return name;
            }
            throw new UnknownTypeException("the type \"" + name + "\" does not exist");
        }
        if (user.getTypeParameters().contains(name)) {
            if (inStaticMember) {
                throw new UnknownTypeException("a static member cannot use the type parameter " + name);
            }
            return name;
        }
        String nearby = packageOf(user) + "." + name;
        if (byFullName.containsKey(nearby)) {
            return nearby;
        }
        List<String> elsewhere = byFullName.keySet().stream().filter(n -> n.endsWith("." + name)).sorted().toList();
        if (elsewhere.size() > 1) {
            throw new UnknownTypeException("the type \"" + name + "\" is in several diagrams; write one of "
                    + elsewhere.stream().collect(Collectors.joining(", ")));
        }
        if (elsewhere.size() == 1) {
            return requireVisible(elsewhere.getFirst(), user);
        }
        String known = JdkTypes.findFullName(name);
        if (known == null) {
            throw new UnknownTypeException("the type \"" + name
                    + "\" is unknown; draw it, or write a full name such as java.util.List");
        }
        return known;
    }

    private String requireVisible(String fullName, Interclass user) throws UnknownTypeException {
        Interclass target = byFullName.get(fullName);
        if (target.getDiagram() != user.getDiagram() && target.getVisibility() != Visibility.PUBLIC) {
            throw new UnknownTypeException("the type \"" + target.getName()
                    + "\" is in another diagram and is not public");
        }
        return fullName;
    }

    private void checkArguments(JavaType type, String fullName) throws UnknownTypeException {
        int given = type.arguments().size();
        OptionalInt allowed = fullName.contains(".")
                ? find(fullName).map(i -> OptionalInt.of(i.getTypeParameters().size()))
                        .orElseGet(() -> JdkTypes.parameterCount(fullName))
                : OptionalInt.of(0);
        if (given > 0 && allowed.isPresent() && allowed.getAsInt() != given) {
            throw new UnknownTypeException("\"" + type.name() + "\" takes " + allowed.getAsInt()
                    + " type arguments, not " + given);
        }
    }
}
