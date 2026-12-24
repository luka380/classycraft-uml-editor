package io.github.luka380.classycraft;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.repository.element.Visibility;
import io.github.luka380.classycraft.repository.factory.UmlElementFactory;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Builds models for tests from the notation of UML. Members look like {@code -total: double} or
 * {@code +find(name: String): Order {static}}; a method without a return type is a constructor.
 */
public final class Uml {

    private static final Pattern MEMBER =
            Pattern.compile("([+\\-#~])(\\w+)(\\((.*)\\))?(?:: (.+?))?(?: \\{(\\w+)})?",
                    Pattern.UNICODE_CHARACTER_CLASS);

    private Uml() {
    }

    public static Project project(String name, ClassyNode... children) {
        Project project = new Project(name, "Tester");
        Arrays.asList(children).forEach(project::addChild);
        return project;
    }

    public static PackageNode pack(String name, ClassyNode... children) {
        PackageNode node = new PackageNode(name);
        Arrays.asList(children).forEach(node::addChild);
        return node;
    }

    public static Diagram diagram(String name, ClassyNode... elements) {
        Diagram diagram = new Diagram(name);
        Arrays.asList(elements).forEach(diagram::addChild);
        return diagram;
    }

    /** @param name with type parameters if the class is generic, such as {@code Box<T>} */
    public static UmlClass umlClass(String name, String... members) {
        return umlClass(false, name, members);
    }

    public static UmlClass abstractClass(String name, String... members) {
        return umlClass(true, name, members);
    }

    private static UmlClass umlClass(boolean isAbstract, String name, String... members) {
        UmlClass result = new UmlClass(plainName(name), new Position(0, 0));
        result.setTypeParameters(typeParameters(name));
        List<Attribute> attributes = new ArrayList<>();
        List<Constructor> constructors = new ArrayList<>();
        List<Method> methods = new ArrayList<>();
        for (String member : members) {
            Matcher m = match(member);
            if (m.group(3) == null) {
                attributes.add(new Attribute(visibility(m), m.group(2), JavaType.parse(m.group(5)),
                        "static".equals(m.group(6))));
            } else if (m.group(5) == null) {
                constructors.add(new Constructor(visibility(m), parameters(m.group(4))));
            } else {
                methods.add(method(m, MethodKind.NORMAL));
            }
        }
        result.setMembers(isAbstract, attributes, constructors, methods);
        return result;
    }

    public static UmlInterface umlInterface(String name, String... methods) {
        UmlInterface result = new UmlInterface(plainName(name), new Position(0, 0));
        result.setTypeParameters(typeParameters(name));
        result.setMethods(Arrays.stream(methods).map(m -> method(match(m), MethodKind.ABSTRACT)).toList());
        return result;
    }

    public static UmlEnum umlEnum(String name, String... values) {
        UmlEnum result = new UmlEnum(name, new Position(0, 0));
        result.setValues(List.of(values));
        return result;
    }

    public static <T extends Interclass> T at(T box, int x, int y) {
        box.setPosition(new Position(x, y));
        return box;
    }

    public static Connection connect(ConnectionType type, Interclass from, Interclass to) {
        return new UmlElementFactory().createConnection(type, from, to);
    }

    public static Connection generalization(Interclass child, Interclass parent, String... typeArguments) {
        Connection result = connect(ConnectionType.GENERALIZATION, child, parent);
        result.setTypeArguments(Arrays.stream(typeArguments).map(JavaType::parse).toList());
        return result;
    }

    public static Association association(ConnectionType type, Interclass whole, Interclass part, String attribute,
                                          Multiplicity multiplicity) {
        Association result = (Association) connect(type, whole, part);
        result.setAttribute(Visibility.PRIVATE, attribute, multiplicity);
        return result;
    }

    private static Matcher match(String member) {
        Matcher matcher = MEMBER.matcher(member);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Not a member: " + member);
        }
        return matcher;
    }

    private static Method method(Matcher m, MethodKind usual) {
        MethodKind kind = m.group(6) == null ? usual : MethodKind.valueOf(m.group(6).toUpperCase());
        return new Method(visibility(m), m.group(2), JavaType.parseReturnType(m.group(5)), kind,
                parameters(m.group(4)));
    }

    private static Visibility visibility(Matcher m) {
        return switch (m.group(1)) {
            case "+" -> Visibility.PUBLIC;
            case "-" -> Visibility.PRIVATE;
            case "#" -> Visibility.PROTECTED;
            default -> Visibility.PACKAGE;
        };
    }

    /** Splits at the commas between parameters, which are followed by a name and a colon. */
    private static List<Parameter> parameters(String text) {
        return text.isBlank() ? List.of() : Arrays.stream(text.split(", (?=\\w+: )")).map(p -> p.split(": "))
                .map(p -> new Parameter(p[0], JavaType.parse(p[1]))).toList();
    }

    private static String plainName(String name) {
        return name.replaceFirst("<.*", "");
    }

    private static List<String> typeParameters(String name) {
        return name.contains("<") ? List.of(name.replaceAll(".*<|>", "").split(", ")) : List.of();
    }
}
