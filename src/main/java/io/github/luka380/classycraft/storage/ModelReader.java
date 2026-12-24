package io.github.luka380.classycraft.storage;

import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.repository.factory.ElementFactory;
import io.github.luka380.classycraft.repository.factory.UmlElementFactory;
import io.github.luka380.classycraft.storage.FileFormat.BoxData;
import io.github.luka380.classycraft.storage.FileFormat.ConnectionData;
import io.github.luka380.classycraft.storage.FileFormat.DiagramData;
import io.github.luka380.classycraft.storage.FileFormat.ElementData;
import io.github.luka380.classycraft.storage.FileFormat.MethodData;
import io.github.luka380.classycraft.storage.FileFormat.NodeData;
import io.github.luka380.classycraft.storage.FileFormat.PackageData;
import io.github.luka380.classycraft.storage.FileFormat.ParameterData;
import io.github.luka380.classycraft.storage.FileFormat.ProjectData;
import io.github.luka380.classycraft.storage.FileFormat.StyleData;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Builds the model from the records of the file format. Everything goes through the same checks as
 * input from the user, so a file cannot bring the model into a state the editor could not make.
 */
final class ModelReader {

    private final ElementFactory factory = new UmlElementFactory();

    Project toProject(ProjectData data) {
        Project project = new Project(data.name(), data.author());
        all(data.children(), "an entry of " + project.getName()).forEach(child -> addNode(project, child));
        return project;
    }

    /** Each node is added before its children, so that the limit on the depth stops hostile files early. */
    private void addNode(ClassyNodeComposite parent, NodeData data) {
        switch (data) {
            case PackageData packageData -> {
                PackageNode node = new PackageNode(packageData.name());
                parent.addChild(node);
                all(packageData.children(), "an entry of " + node.getName()).forEach(child -> addNode(node, child));
            }
            case DiagramData diagramData -> parent.addChild(toDiagram(diagramData));
        }
    }

    Diagram toDiagram(DiagramData data) {
        Diagram diagram = new Diagram(data.name());
        diagram.setDescription(data.description());
        Map<String, Interclass> boxes = new HashMap<>();
        for (ElementData element : all(data.elements(), "an element of " + diagram.getName())) {
            if (element instanceof BoxData box) {
                Interclass interclass = toInterclass(box);
                boxes.put(interclass.getName(), interclass);
            }
        }
        for (ElementData element : data.elements()) {
            DiagramElement added = switch (element) {
                case BoxData box -> boxes.get(box.name().strip());
                case ConnectionData connection -> toConnection(connection, boxes);
            };
            if (added.getParent() != null) {
                throw new ValidationException("The name \"" + added.getName() + "\" is used twice in one diagram.");
            }
            if (added instanceof Connection connection) {
                diagram.requireAllowed(connection, null);
            }
            diagram.addChild(added);
        }
        return diagram;
    }

    private Interclass toInterclass(BoxData data) {
        Interclass box = factory.createInterclass(require(data.type(), "the type of a box"), data.name(),
                new Position(orZero(data.x()), orZero(data.y())));
        box.setVisibility(require(data.visibility(), "the visibility of " + box.getName()));
        box.setDescription(data.description());
        box.setTypeParameters(all(data.typeParameters(), "a type parameter"));
        box.setSize(new Size(orZero(data.width()), orZero(data.height())));
        box.setRotation(orZero(data.rotation()));
        box.setStyle(style(data.style()));
        boolean isAbstract = Boolean.TRUE.equals(data.isAbstract());
        List<Method> methods = all(data.methods(), "a method").stream().map(ModelReader::method).toList();
        switch (box) {
            case UmlClass umlClass -> umlClass.setMembers(isAbstract, attributes(data), constructors(data), methods);
            case UmlInterface umlInterface -> umlInterface.setMethods(methods);
            case UmlEnum umlEnum -> umlEnum.setValues(all(data.values(), "a value"));
            default -> throw new IllegalStateException("Unknown element " + box.getKind());
        }
        return box;
    }

    private static List<Attribute> attributes(BoxData data) {
        return all(data.attributes(), "an attribute").stream().map(a -> new Attribute(
                require(a.visibility(), "a visibility"), a.name(), JavaType.parse(a.type()), a.isStatic())).toList();
    }

    private static List<Constructor> constructors(BoxData data) {
        return all(data.constructors(), "a constructor").stream().map(c -> new Constructor(
                require(c.visibility(), "a visibility"), parameters(c.parameters()))).toList();
    }

    private static Method method(MethodData data) {
        return new Method(require(data.visibility(), "a visibility"), data.name(),
                JavaType.parseReturnType(data.returnType()), require(data.methodKind(), "the kind of a method"),
                parameters(data.parameters()));
    }

    private static List<Parameter> parameters(List<ParameterData> data) {
        return all(data, "a parameter").stream().map(p -> new Parameter(p.name(), JavaType.parse(p.type()))).toList();
    }

    private Connection toConnection(ConnectionData data, Map<String, Interclass> boxes) {
        Connection connection = factory.createConnection(require(data.type(), "the type of a connection"),
                end(data.from(), boxes), end(data.to(), boxes));
        connection.setName(data.label());
        connection.setDescription(data.description());
        connection.setStyle(style(data.style()));
        connection.setTypeArguments(JavaType.parseList(String.join(", ", all(data.typeArguments(), "a type argument"))));
        if (connection instanceof Association association) {
            association.setAttribute(require(data.visibility(), "a visibility"), data.attribute(),
                    require(data.multiplicity(), "a multiplicity"));
        }
        return connection;
    }

    private static Interclass end(String name, Map<String, Interclass> boxes) {
        Interclass box = name == null ? null : boxes.get(name.strip());
        if (box == null) {
            throw new ValidationException("A connection leads to \"" + name + "\", which is not in the diagram.");
        }
        return box;
    }

    private static ElementStyle style(StyleData data) {
        return data == null ? ElementStyle.DEFAULT : new ElementStyle(color(data.line()), color(data.fill()),
                data.lineWidth(), data.font(), data.fontSize());
    }

    private static int color(String text) {
        if (text == null || !text.matches("#[0-9a-fA-F]{6}")) {
            throw new ValidationException("A colour is not written as #rrggbb.");
        }
        return Integer.parseInt(text.substring(1), 16);
    }

    private static <T> T require(T value, String what) {
        if (value == null) {
            throw new ValidationException("In one place, " + what + " is missing.");
        }
        return value;
    }

    /** A list from a file can contain {@code null}. */
    private static <T> List<T> all(List<T> values, String what) {
        values.forEach(value -> require(value, what));
        return values;
    }

    private static int orZero(Integer value) {
        return Objects.requireNonNullElse(value, 0);
    }
}
