package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * A method with resolved types, as one class sees it.
 *
 * @param declaredIn     the class it is written in
 * @param erasures       the forms this method and the ones it overrides have after type erasure
 */
record Signature(Interclass declaredIn, Visibility visibility, MethodKind kind, String name, JavaType returnType,
                 List<JavaType> parameterTypes, List<String> parameterNames, Set<String> erasures) {

    /** Methods with the same key override each other. */
    String key() {
        return name + parameterTypes.stream().map(JavaType::toString).collect(Collectors.joining(", ", "(", ")"));
    }

    boolean isStatic() {
        return kind == MethodKind.STATIC;
    }

    boolean isAbstract() {
        return kind == MethodKind.ABSTRACT;
    }

    static JavaType erase(JavaType type) {
        if (type.isBuiltIn()) {
            return type;
        }
        String name = type.name().contains(".") ? type.name() : "java.lang.Object";
        return new JavaType(JavaType.Wildcard.NONE, name, List.of(), type.dimensions());
    }

    static String eraseKey(String name, List<JavaType> parameterTypes) {
        return name + parameterTypes.stream().map(p -> erase(p).toString()).collect(Collectors.joining(", ", "(", ")"));
    }

    /** The method as a subclass sees it that gives the type parameters these values. */
    Signature substitute(Map<String, JavaType> values) {
        return mapTypes(type -> type.substitute(values));
    }

    /** The method as a subclass sees it that names its parent without type arguments. */
    Signature toRaw() {
        return mapTypes(Signature::erase);
    }

    private Signature mapTypes(UnaryOperator<JavaType> mapper) {
        return new Signature(declaredIn, visibility, kind, name, mapper.apply(returnType),
                parameterTypes.stream().map(mapper).toList(), parameterNames, erasures);
    }

    Signature withErasuresOf(Stream<Signature> overridden) {
        Set<String> all = Stream.concat(Stream.of(this), overridden)
                .flatMap(s -> s.erasures().stream()).collect(Collectors.toSet());
        return new Signature(declaredIn, visibility, kind, name, returnType, parameterTypes, parameterNames, all);
    }
}
