package io.github.luka380.classycraft.storage;

import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Visibility;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import java.util.List;

/**
 * The content of project and template files.
 *
 * <p>These records are separate from the model on purpose. A file can only ever become one of the
 * records listed here; it cannot name a Java class to load.
 */
final class FileFormat {

    static final int VERSION = 1;
    static final String PROJECT = "classycraft-project";
    static final String TEMPLATE = "classycraft-template";

    private FileFormat() {
    }

    record ProjectFile(String format, int version, ProjectData project) {
    }

    record TemplateFile(String format, int version, DiagramData diagram) {
    }

    record ProjectData(String name, String author, List<NodeData> children) {

        ProjectData {
            children = orEmpty(children);
        }
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
    @JsonSubTypes({
        @JsonSubTypes.Type(value = PackageData.class, name = "package"),
        @JsonSubTypes.Type(value = DiagramData.class, name = "diagram")})
    sealed interface NodeData {
    }

    record PackageData(String name, List<NodeData> children) implements NodeData {

        PackageData {
            children = orEmpty(children);
        }
    }

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    record DiagramData(String name, String description, List<ElementData> elements) implements NodeData {

        DiagramData {
            elements = orEmpty(elements);
        }
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "kind")
    @JsonSubTypes({
        @JsonSubTypes.Type(value = BoxData.class, name = "box"),
        @JsonSubTypes.Type(value = ConnectionData.class, name = "connection")})
    sealed interface ElementData {
    }

    /** A class, interface or enum. Lists that a type does not use are left out. */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    record BoxData(InterclassType type, String name, Visibility visibility, String description,
                   List<String> typeParameters, Integer x, Integer y, Integer width, Integer height,
                   Integer rotation, StyleData style, Boolean isAbstract, List<AttributeData> attributes,
                   List<ConstructorData> constructors, List<MethodData> methods, List<String> values)
            implements ElementData {

        BoxData {
            typeParameters = orEmpty(typeParameters);
            attributes = orEmpty(attributes);
            constructors = orEmpty(constructors);
            methods = orEmpty(methods);
            values = orEmpty(values);
        }
    }

    /** The ends are names of boxes, which are unique in a diagram. */
    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    record ConnectionData(ConnectionType type, String label, String from, String to, String description,
                          StyleData style, List<String> typeArguments, String attribute, Visibility visibility,
                          Multiplicity multiplicity) implements ElementData {

        ConnectionData {
            typeArguments = orEmpty(typeArguments);
        }
    }

    record AttributeData(Visibility visibility, String name, String type, boolean isStatic) {
    }

    record ConstructorData(Visibility visibility, List<ParameterData> parameters) {

        ConstructorData {
            parameters = orEmpty(parameters);
        }
    }

    record MethodData(Visibility visibility, String name, String returnType, MethodKind methodKind,
                      List<ParameterData> parameters) {

        MethodData {
            parameters = orEmpty(parameters);
        }
    }

    record ParameterData(String name, String type) {
    }

    /** Colours are written like in HTML, for example {@code #1f2937}. */
    record StyleData(String line, String fill, int lineWidth, String font, int fontSize) {
    }

    private static <T> List<T> orEmpty(List<T> list) {
        return list == null ? List.of() : list;
    }
}
