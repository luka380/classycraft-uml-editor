package io.github.luka380.classycraft.storage;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.storage.FileFormat.AttributeData;
import io.github.luka380.classycraft.storage.FileFormat.BoxData;
import io.github.luka380.classycraft.storage.FileFormat.ConnectionData;
import io.github.luka380.classycraft.storage.FileFormat.ConstructorData;
import io.github.luka380.classycraft.storage.FileFormat.DiagramData;
import io.github.luka380.classycraft.storage.FileFormat.ElementData;
import io.github.luka380.classycraft.storage.FileFormat.MethodData;
import io.github.luka380.classycraft.storage.FileFormat.NodeData;
import io.github.luka380.classycraft.storage.FileFormat.PackageData;
import io.github.luka380.classycraft.storage.FileFormat.ParameterData;
import io.github.luka380.classycraft.storage.FileFormat.ProjectData;
import io.github.luka380.classycraft.storage.FileFormat.StyleData;
import java.util.List;

/** Turns the model into the records of the file format. */
final class ModelWriter {

    private ModelWriter() {
    }

    static ProjectData toData(Project project) {
        return new ProjectData(project.getName(), project.getAuthor(), children(project));
    }

    private static List<NodeData> children(ClassyNodeComposite parent) {
        return parent.getChildren().stream().map(ModelWriter::node).toList();
    }

    private static NodeData node(ClassyNode node) {
        return node instanceof Diagram diagram ? toData(diagram)
                : new PackageData(node.getName(), children((PackageNode) node));
    }

    static DiagramData toData(Diagram diagram) {
        return new DiagramData(diagram.getName(), diagram.getDescription(),
                diagram.getElements().stream().map(ModelWriter::element).toList());
    }

    private static ElementData element(DiagramElement element) {
        return element instanceof Connection connection ? connection(connection) : box((Interclass) element);
    }

    private static BoxData box(Interclass box) {
        UmlClass umlClass = box instanceof UmlClass c ? c : null;
        List<Method> methods = umlClass != null ? umlClass.getMethods()
                : box instanceof UmlInterface umlInterface ? umlInterface.getMethods() : List.of();
        return new BoxData(box.getType(), box.getName(), box.getVisibility(), box.getDescription(),
                box.getTypeParameters(), box.getPosition().x(), box.getPosition().y(),
                orNull(box.getSize().width()), orNull(box.getSize().height()), orNull(box.getRotation()),
                style(box.getStyle()),
                umlClass == null ? null : umlClass.isAbstractClass(),
                umlClass == null ? null : umlClass.getAttributes().stream().map(a -> new AttributeData(
                        a.getVisibility(), a.getName(), a.getType().toString(), a.isStatic())).toList(),
                umlClass == null ? null : umlClass.getConstructors().stream().map(c -> new ConstructorData(
                        c.getVisibility(), parameters(c.getParameters()))).toList(),
                methods.stream().map(m -> new MethodData(m.getVisibility(), m.getName(),
                        m.getReturnType().toString(), m.getKind(), parameters(m.getParameters()))).toList(),
                box instanceof UmlEnum umlEnum ? umlEnum.getValues() : null);
    }

    private static List<ParameterData> parameters(List<Parameter> parameters) {
        return parameters.stream().map(p -> new ParameterData(p.name(), p.type().toString())).toList();
    }

    private static ConnectionData connection(Connection connection) {
        Association association = connection instanceof Association a ? a : null;
        return new ConnectionData(connection.getType(), connection.getName(), connection.getFrom().getName(),
                connection.getTo().getName(), connection.getDescription(), style(connection.getStyle()),
                connection.getTypeArguments().stream().map(JavaType::toString).toList(),
                association == null ? null : association.getAttributeName(),
                association == null ? null : association.getAttributeVisibility(),
                association == null ? null : association.getMultiplicity());
    }

    /** The standard look is left out of the file. */
    private static StyleData style(ElementStyle style) {
        return style.equals(ElementStyle.DEFAULT) ? null : new StyleData(color(style.lineColor()),
                color(style.fillColor()), style.lineWidth(), style.fontFamily(), style.fontSize());
    }

    private static String color(int rgb) {
        return String.format("#%06x", rgb);
    }

    private static Integer orNull(int value) {
        return value == 0 ? null : value;
    }
}
