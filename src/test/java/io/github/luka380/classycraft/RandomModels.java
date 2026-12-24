package io.github.luka380.classycraft;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.repository.element.Visibility;
import io.github.luka380.classycraft.repository.factory.ElementFactory;
import io.github.luka380.classycraft.repository.factory.UmlElementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** Makes random but valid models. The same seed always gives the same model. */
public final class RandomModels {

    private static final List<String> CLASS_NAMES = List.of("Order", "Customer", "Item", "Shop", "Status", "Node",
            "Visitor", "Box", "List", "Date", "Event", "String", "Object", "Override", "Repository", "Task");
    private static final List<String> METHOD_NAMES =
            List.of("run", "find", "size", "toString", "equals", "hashCode", "name", "close", "accept",
                    "compareTo", "clone");
    private static final List<String> PARAMETERS = List.of("a", "b", "c");

    private final Random random;
    private final ElementFactory factory = new UmlElementFactory();

    public RandomModels(long seed) {
        random = new Random(seed);
    }

    public Project project() {
        Project project = new Project("Random project", "Tester");
        for (int i = 0; i < 1 + random.nextInt(2); i++) {
            PackageNode packageNode = new PackageNode(i == 0 ? "main package" : "class");
            project.addChild(packageNode);
            for (int j = 0; j < 1 + random.nextInt(2); j++) {
                packageNode.addChild(diagram("Diagram " + j));
            }
            if (random.nextBoolean()) {
                PackageNode inner = new PackageNode("inner");
                packageNode.addChild(inner);
                inner.addChild(diagram("order"));
            }
        }
        return project;
    }

    public Diagram diagram(String name) {
        Diagram diagram = new Diagram(name);
        diagram.setDescription(random.nextBoolean() ? "First line\nwith */ and \\u002a/ inside" : "");
        int boxes = 2 + random.nextInt(6);
        for (int i = 0; i < boxes; i++) {
            Interclass box = interclass(pick(CLASS_NAMES));
            if (diagram.isNameFree(box.getName(), null)) {
                diagram.addChild(box);
            }
        }
        for (int i = 0; i < boxes * 2; i++) {
            Connection connection = connection(diagram);
            if (connection != null) {
                diagram.addChild(connection);
            }
        }
        return diagram;
    }

    public Interclass interclass(String name) {
        InterclassType type = pick(List.of(InterclassType.CLASS, InterclassType.CLASS, InterclassType.INTERFACE,
                InterclassType.INTERFACE, InterclassType.ENUM));
        Interclass box = factory.createInterclass(type, name, new Position(random.nextInt(900), random.nextInt(600)));
        change(box);
        return box;
    }

    /** Gives a box new random members and a new look. */
    public void change(Interclass box) {
        box.setDescription(random.nextInt(4) == 0 ? "Ends */ early \\u002a\\u002f class X {" : "");
        box.setVisibility(random.nextInt(5) == 0 ? Visibility.PACKAGE : Visibility.PUBLIC);
        box.setSize(random.nextBoolean() ? Size.AUTOMATIC : new Size(random.nextInt(300), random.nextInt(300)));
        box.setRotation(random.nextInt(4) * 90);
        box.setStyle(style());
        if (box instanceof UmlEnum umlEnum) {
            umlEnum.setValues(List.of("RED", "GREEN", "BLUE").subList(0, random.nextInt(4)));
            return;
        }
        for (int attempt = 0; attempt < 50; attempt++) {
            try {
                box.setTypeParameters(random.nextInt(3) == 0 ? List.of("T") : List.of());
                boolean isAbstract = random.nextInt(3) == 0;
                if (box instanceof UmlClass umlClass) {
                    umlClass.setMembers(isAbstract, many(this::attribute), many(this::constructor),
                            many(() -> method(isAbstract
                                    ? List.of(MethodKind.NORMAL, MethodKind.ABSTRACT, MethodKind.STATIC)
                                    : List.of(MethodKind.NORMAL, MethodKind.NORMAL, MethodKind.STATIC),
                                    pick(List.of(Visibility.PUBLIC, Visibility.PUBLIC, Visibility.PROTECTED)))));
                } else {
                    ((UmlInterface) box).setMethods(many(() -> method(List.of(MethodKind.ABSTRACT,
                            MethodKind.ABSTRACT, MethodKind.DEFAULT, MethodKind.STATIC), Visibility.PUBLIC)));
                }
                return;
            } catch (ValidationException duplicateMember) {
                // Try other members.
            }
        }
    }

    public ElementStyle style() {
        return random.nextBoolean() ? ElementStyle.DEFAULT : new ElementStyle(random.nextInt(0x1000000),
                random.nextInt(0x1000000), 1 + random.nextInt(5), "Serif", 8 + random.nextInt(20));
    }

    /** A connection that the rules allow in this diagram, or null when none was found. */
    public Connection connection(Diagram diagram) {
        List<Interclass> boxes = diagram.getInterclasses();
        for (int attempt = 0; attempt < 20 && !boxes.isEmpty(); attempt++) {
            Connection connection = factory.createConnection(pick(List.of(ConnectionType.GENERALIZATION,
                    ConnectionType.GENERALIZATION, ConnectionType.AGGREGATION, ConnectionType.COMPOSITION,
                    ConnectionType.DEPENDENCY)), pick(boxes), pick(boxes));
            if (!connection.getTo().getTypeParameters().isEmpty() && random.nextInt(4) > 0) {
                String argument = pick(List.of("String", "Integer", "List<String>"));
                connection.setTypeArguments(List.of(JavaType.parse(argument)));
            }
            if (connection instanceof Association association) {
                association.setAttribute(pick(List.of(Visibility.values())), "field" + random.nextInt(5),
                        pick(List.of(Multiplicity.values())));
            }
            connection.setName(random.nextBoolean() ? "" : "label " + random.nextInt(9));
            try {
                diagram.requireAllowed(connection, null);
                return connection;
            } catch (ValidationException notAllowed) {
                // Try another one.
            }
        }
        return null;
    }

    private Attribute attribute() {
        return new Attribute(pick(List.of(Visibility.values())), "attribute" + random.nextInt(9), type(),
                random.nextInt(4) == 0);
    }

    private Constructor constructor() {
        return new Constructor(pick(List.of(Visibility.values())), parameters());
    }

    private Method method(List<MethodKind> kinds, Visibility visibility) {
        JavaType returnType = switch (random.nextInt(4)) {
            case 0 -> JavaType.VOID;
            case 1 -> JavaType.of("int");
            default -> type();
        };
        return new Method(visibility, pick(METHOD_NAMES), returnType, pick(kinds), parameters());
    }

    private List<Parameter> parameters() {
        return PARAMETERS.subList(0, random.nextInt(3)).stream().map(name -> new Parameter(name, type())).toList();
    }

    private JavaType type() {
        return JavaType.parse(pick(List.of("int", "boolean", "char", "byte", "double[]", "String", "String", "Object",
                "T", "Order", "Customer", "List<String>", "List<Order>", "Map<String, List<int[]>>",
                "Set<? extends Order>", "java.util.Date", "Optional<T>")));
    }

    private <T> List<T> many(Supplier<T> supplier) {
        List<T> list = new ArrayList<>();
        int count = random.nextInt(4);
        for (int i = 0; i < count; i++) {
            list.add(supplier.get());
        }
        return list;
    }

    public <T> T pick(List<T> list) {
        return list.get(random.nextInt(list.size()));
    }

    public int number(int bound) {
        return random.nextInt(bound);
    }
}
