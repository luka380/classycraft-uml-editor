package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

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
        checkArgumentCount(type, fullName);
        List<JavaType> arguments = new ArrayList<>();
        for (JavaType argument : type.arguments()) {
            arguments.add(resolve(argument, user, inStaticMember));
        }
        if (!arguments.isEmpty() && !byFullName.containsKey(fullName)) {
            checkBounds(type, JdkTypes.find(fullName).orElseThrow(), arguments);
        }
        return new JavaType(type.wildcard(), fullName, arguments, type.dimensions());
    }

    private String resolveName(String name, Interclass user, boolean inStaticMember) throws UnknownTypeException {
        if (name.contains(".")) {
            if (byFullName.containsKey(name)) {
                return requireVisible(name, user);
            }
            // "Map.Entry" is enough for a nested class of a well-known one.
            int dot = name.indexOf('.');
            String outer = JdkTypes.findFullName(name.substring(0, dot));
            for (String candidate : outer == null ? List.of(name) : List.of(name, outer + name.substring(dot))) {
                if (JdkTypes.find(candidate).isPresent()) {
                    return candidate;
                }
            }
            throw new UnknownTypeException("the type \"" + name + "\" does not exist or cannot be used");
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

    private void checkArgumentCount(JavaType type, String fullName) throws UnknownTypeException {
        int given = type.arguments().size();
        int allowed = !fullName.contains(".") ? 0 : find(fullName).map(i -> i.getTypeParameters().size())
                .orElseGet(() -> JdkTypes.find(fullName).orElseThrow().getTypeParameters().length);
        if (given > 0 && allowed != given) {
            throw new UnknownTypeException("\"" + type.name() + "\" takes " + allowed
                    + " type arguments, not " + given);
        }
    }

    /** For example, the first type argument of {@code java.util.EnumMap} must be an enum. */
    private void checkBounds(JavaType type, Class<?> generic, List<JavaType> arguments) throws UnknownTypeException {
        List<List<JavaType>> bounds = JdkTypes.bounds(generic, arguments);
        for (int i = 0; i < arguments.size(); i++) {
            JavaType argument = arguments.get(i);
            JavaType plain = argument.withWildcard(JavaType.Wildcard.NONE);
            for (JavaType bound : bounds.get(i)) {
                boolean fits = switch (argument.wildcard()) {
                    case ANY -> true;
                    case EXTENDS -> isSubtype(plain, bound) || isSubtype(bound, plain);
                    default -> isSubtype(plain, bound);
                };
                if (!fits) {
                    throw new UnknownTypeException("\"" + type.name() + "\" does not accept the type argument \""
                            + type.arguments().get(i) + "\", because it is no " + Signature.erase(bound));
                }
            }
        }
    }

    /**
     * Whether a type can be used where another one is wanted, as far as Java's own classes are
     * concerned. Both must be resolved. In case of doubt the answer is no.
     */
    boolean isSubtype(JavaType type, JavaType wanted) {
        if (type.equals(wanted) || wanted.equals(JavaType.of("java.lang.Object"))) {
            return true;
        }
        if (type.isBuiltIn() || type.dimensions() > 0 || wanted.dimensions() > 0) {
            return false;
        }
        if (type.name().equals(wanted.name())) {
            return wanted.arguments().isEmpty() || type.arguments().size() == wanted.arguments().size()
                    && IntStream.range(0, wanted.arguments().size())
                            .allMatch(i -> contains(wanted.arguments().get(i), type.arguments().get(i)));
        }
        return parentsOf(type).stream().anyMatch(parent -> isSubtype(parent, wanted));
    }

    private List<JavaType> parentsOf(JavaType type) {
        boolean isEnum = find(type.name()).filter(i -> i.getType() == InterclassType.ENUM).isPresent();
        return isEnum ? List.of(JavaType.of("java.lang.Enum").withArguments(List.of(type))) : JdkTypes.parentsOf(type);
    }

    /** Whether a wanted type argument, which can be a wildcard, allows the given one. */
    private boolean contains(JavaType wanted, JavaType given) {
        if (wanted.equals(given) || wanted.wildcard() == JavaType.Wildcard.ANY) {
            return true;
        }
        JavaType bound = wanted.withWildcard(JavaType.Wildcard.NONE);
        return given.wildcard() == JavaType.Wildcard.NONE && switch (wanted.wildcard()) {
            case EXTENDS -> isSubtype(given, bound);
            case SUPER -> isSubtype(bound, given);
            default -> false;
        };
    }
}
