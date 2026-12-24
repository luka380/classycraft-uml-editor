package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.export.PackageNames;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds every attribute, parameter, return type and type argument of a project that means a class,
 * so that they get its new name together with it.
 */
final class ClassRename {

    private final Interclass box;
    private final String oldName;
    private final String newName;
    private final String packageName;
    private final List<Diagram> diagrams;

    private ClassRename(Interclass box, String newName) {
        this.box = box;
        this.oldName = box.getName();
        this.newName = newName;
        Project project = box.getProject().orElseThrow();
        packageName = new PackageNames(project).asMap().get(box.getDiagram());
        diagrams = project.stream().filter(Diagram.class::isInstance).map(Diagram.class::cast).toList();
    }

    /**
     * @param edited a copy of the box with its new values
     * @return the new values for the box and for all other elements that change with it
     */
    static Map<DiagramElement, DiagramElement> edits(Interclass box, Interclass edited) {
        Map<DiagramElement, DiagramElement> edits = new LinkedHashMap<>();
        edits.put(box, edited);
        if (!edited.getName().equals(box.getName())) {
            new ClassRename(box, edited.getName()).addTo(edits);
        }
        return edits;
    }

    private void addTo(Map<DiagramElement, DiagramElement> edits) {
        for (Diagram diagram : diagrams) {
            for (DiagramElement element : diagram.getElements()) {
                DiagramElement copy = edits.getOrDefault(element, element.copy());
                switch (copy) {
                    case UmlClass umlClass -> renameIn(umlClass, diagram);
                    case UmlInterface umlInterface ->
                            umlInterface.setMethods(methods(umlInterface.getMethods(), umlInterface, diagram));
                    case Connection connection -> connection.setTypeArguments(connection.getTypeArguments().stream()
                            .map(type -> rename(type, connection.getFrom(), diagram)).toList());
                    default -> {
                        // An enum has no types.
                    }
                }
                if (!copy.hasSameValues(element)) {
                    edits.put(element, copy);
                }
            }
        }
    }

    private void renameIn(UmlClass user, Diagram diagram) {
        List<Attribute> attributes = user.getAttributes().stream().map(a -> new Attribute(a.getVisibility(),
                a.getName(), rename(a.getType(), user, diagram), a.isStatic())).toList();
        List<Constructor> constructors = user.getConstructors().stream().map(c -> new Constructor(
                c.getVisibility(), parameters(c.getParameters(), user, diagram))).toList();
        user.setMembers(user.isAbstractClass(), attributes, constructors,
                methods(user.getMethods(), user, diagram));
    }

    private List<Method> methods(List<Method> methods, Interclass user, Diagram diagram) {
        return methods.stream().map(m -> new Method(m.getVisibility(), m.getName(),
                rename(m.getReturnType(), user, diagram), m.getKind(),
                parameters(m.getParameters(), user, diagram))).toList();
    }

    private List<Parameter> parameters(List<Parameter> parameters, Interclass user, Diagram diagram) {
        return parameters.stream().map(p -> new Parameter(p.name(), rename(p.type(), user, diagram))).toList();
    }

    private JavaType rename(JavaType type, Interclass user, Diagram diagram) {
        JavaType renamed = type.mapNames(name -> {
            boolean isMeant = name.equals(packageName + "." + oldName)
                    || name.equals(oldName) && isSimpleNameOfBox(oldName, user, diagram);
            if (!isMeant) {
                return name;
            }
            return !name.contains(".") && isSimpleNameOfBox(newName, user, diagram) ? newName
                    : packageName + "." + newName;
        });
        if (!renamed.equals(type) && renamed.toString().length() > Limits.TYPE_LENGTH) {
            throw new ValidationException("With the new name, the type " + type + " in " + user.getName()
                    + " would be too long.");
        }
        return renamed;
    }

    /** Whether a class of the given diagram can use this name without a package for the box. */
    private boolean isSimpleNameOfBox(String name, Interclass user, Diagram diagram) {
        if (user.getTypeParameters().contains(name)) {
            return false;
        }
        return diagram == box.getDiagram() || diagrams.stream().filter(d -> d != box.getDiagram())
                .flatMap(d -> d.getInterclasses().stream()).noneMatch(i -> i.getName().equals(name));
    }
}
