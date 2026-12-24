package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

/**
 * A Java type as the user writes it, for example {@code Map<String, List<int[]>>}.
 *
 * @param wildcard   {@code NONE}, except for a type argument that starts with a question mark
 * @param name       simple or full name; empty for a plain {@code ?}
 * @param arguments  type arguments
 * @param dimensions number of array brackets
 */
public record JavaType(Wildcard wildcard, String name, List<JavaType> arguments, int dimensions) {

    public static final JavaType VOID = new JavaType(Wildcard.NONE, "void", List.of(), 0);
    public static final JavaType OBJECT = of("Object");

    private static final Set<String> PRIMITIVES =
            Set.of("boolean", "byte", "short", "char", "int", "long", "float", "double");
    private static final int MAX_DEPTH = 10;
    private static final int MAX_DIMENSIONS = 5;

    /** The forms a type argument can take. */
    public enum Wildcard {
        NONE(""),
        ANY("?"),
        EXTENDS("? extends "),
        SUPER("? super ");

        private final String prefix;

        Wildcard(String prefix) {
            this.prefix = prefix;
        }
    }

    public JavaType {
        arguments = List.copyOf(arguments);
    }

    public static JavaType of(String name) {
        return new JavaType(Wildcard.NONE, name, List.of(), 0);
    }

    /** Reads the type of a field or parameter. */
    public static JavaType parse(String text) {
        JavaType type = parseReturnType(text);
        if (type.isVoid()) {
            throw new ValidationException("\"void\" can only be the return type of a method.");
        }
        return type;
    }

    /** Reads the return type of a method, which may also be {@code void}. */
    public static JavaType parseReturnType(String text) {
        Parser parser = new Parser(text);
        JavaType type = parser.type(0);
        parser.expectEnd();
        return type;
    }

    /** Reads a list such as {@code String, List<Order>}. Blank text is an empty list. */
    public static List<JavaType> parseList(String text) {
        List<JavaType> types = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return types;
        }
        Parser parser = new Parser(text);
        do {
            JavaType type = parser.type(0);
            parser.requireReference(type);
            types.add(type);
        } while (parser.take(','));
        parser.expectEnd();
        Limits.requireAtMost(types.size(), Limits.TYPE_PARAMETERS, "type arguments");
        return types;
    }

    public static String join(List<JavaType> types) {
        return types.stream().map(JavaType::toString).collect(Collectors.joining(", "));
    }

    public boolean isVoid() {
        return name.equals("void");
    }

    /** True for {@code int}, false for {@code int[]}. */
    public boolean isPrimitive() {
        return dimensions == 0 && PRIMITIVES.contains(name);
    }

    /** True when the name itself stands for no class: a primitive, void or a plain question mark. */
    public boolean isBuiltIn() {
        return wildcard == Wildcard.ANY || isVoid() || PRIMITIVES.contains(name);
    }

    public JavaType withArguments(List<JavaType> newArguments) {
        return new JavaType(wildcard, name, newArguments, dimensions);
    }

    public JavaType withWildcard(Wildcard newWildcard) {
        return new JavaType(newWildcard, name, arguments, dimensions);
    }

    /** Replaces type parameters by real types, also inside arguments and arrays. */
    public JavaType substitute(Map<String, JavaType> values) {
        JavaType value = arguments.isEmpty() ? values.get(name) : null;
        if (value != null) {
            return new JavaType(wildcard, value.name, value.arguments, value.dimensions + dimensions);
        }
        return withArguments(arguments.stream().map(a -> a.substitute(values)).toList());
    }

    /** Changes every class name in this type, for example from a simple name to a full one. */
    public JavaType mapNames(UnaryOperator<String> mapper) {
        return new JavaType(wildcard, isBuiltIn() ? name : mapper.apply(name),
                arguments.stream().map(a -> a.mapNames(mapper)).toList(), dimensions);
    }

    @Override
    public String toString() {
        StringBuilder text = new StringBuilder(wildcard.prefix).append(name);
        if (!arguments.isEmpty()) {
            text.append('<').append(join(arguments)).append('>');
        }
        return text.append("[]".repeat(dimensions)).toString();
    }

    /** Recursive descent parser for the part of Java's type syntax that diagrams need. */
    private static final class Parser {

        private final String text;
        private int position;

        Parser(String text) {
            this.text = text == null ? "" : text.strip();
            if (this.text.isEmpty()) {
                throw new ValidationException("The type cannot be empty.");
            }
            Names.requireText(this.text, "type", Limits.TYPE_LENGTH);
        }

        JavaType type(int depth) {
            if (depth > MAX_DEPTH) {
                throw problem("has too many types inside each other");
            }
            String name = qualifiedName();
            List<JavaType> arguments = new ArrayList<>();
            if (take('<')) {
                do {
                    arguments.add(argument(depth + 1));
                } while (take(','));
                if (!take('>')) {
                    throw problem("is missing a \">\"");
                }
                Limits.requireAtMost(arguments.size(), Limits.TYPE_PARAMETERS, "type arguments");
            }
            int dimensions = 0;
            while (take('[')) {
                if (!take(']') || ++dimensions > MAX_DIMENSIONS) {
                    throw problem("has wrong array brackets");
                }
            }
            JavaType type = new JavaType(Wildcard.NONE, name, arguments, dimensions);
            if (type.isBuiltIn() && !arguments.isEmpty() || type.isVoid() && dimensions > 0) {
                throw problem("cannot be built from \"" + name + "\"");
            }
            return type;
        }

        private JavaType argument(int depth) {
            if (!take('?')) {
                JavaType type = type(depth);
                requireReference(type);
                return type;
            }
            Wildcard wildcard = takeWord("extends") ? Wildcard.EXTENDS
                    : takeWord("super") ? Wildcard.SUPER : Wildcard.ANY;
            if (wildcard == Wildcard.ANY) {
                return new JavaType(wildcard, "", List.of(), 0);
            }
            JavaType bound = type(depth);
            requireReference(bound);
            return new JavaType(wildcard, bound.name, bound.arguments, bound.dimensions);
        }

        void requireReference(JavaType type) {
            if (type.isPrimitive() || type.isVoid()) {
                throw problem("cannot use \"" + type + "\" as a type argument; use a class such as Integer");
            }
        }

        private String qualifiedName() {
            List<String> parts = new ArrayList<>();
            do {
                skipSpaces();
                int start = position;
                while (position < text.length() && Character.isJavaIdentifierPart(text.charAt(position))) {
                    position++;
                }
                parts.add(text.substring(start, position));
            } while (take('.'));
            String name = String.join(".", parts);
            if (parts.size() > 1 || !(PRIMITIVES.contains(name) || name.equals("void"))) {
                parts.subList(0, parts.size() - 1).forEach(p -> Names.requireIdentifier(p, "type"));
                String last = parts.getLast();
                if (last.isEmpty()) {
                    throw problem("is not a valid type");
                }
                Names.requireTypeName(last, "type");
            }
            return name;
        }

        boolean take(char wanted) {
            skipSpaces();
            if (position < text.length() && text.charAt(position) == wanted) {
                position++;
                return true;
            }
            return false;
        }

        private boolean takeWord(String word) {
            skipSpaces();
            int end = position + word.length();
            if (text.startsWith(word, position) && end < text.length() && text.charAt(end) == ' ') {
                position = end;
                return true;
            }
            return false;
        }

        private void skipSpaces() {
            while (position < text.length() && text.charAt(position) == ' ') {
                position++;
            }
        }

        void expectEnd() {
            skipSpaces();
            if (position < text.length()) {
                throw problem("is not a valid type");
            }
        }

        private ValidationException problem(String reason) {
            return new ValidationException("The type \"" + text + "\" " + reason + ".");
        }
    }
}
