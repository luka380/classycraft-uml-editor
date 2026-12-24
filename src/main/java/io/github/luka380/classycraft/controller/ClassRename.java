package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.export.JdkTypes;
import io.github.luka380.classycraft.export.PackageNames;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Limits;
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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Finds every attribute, parameter, return type and type argument of a project that means a class,
 * so that they get its new name together with it. All other types go on meaning what they meant.
 */
final class ClassRename {

    /** Stands for the box where its name does not matter; no class can have this name. */
    private static final String THE_BOX = "";

    private final Interclass box;
    private final String oldName;
    private final String newName;
    private final Map<Diagram, String> packageNames;
    /** All other classes of the project by their simple name. */
    private final Map<String, List<Interclass>> others;

    private ClassRename(Interclass box, String newName) {
        this.box = box;
        this.oldName = box.getName();
        this.newName = newName;
        packageNames = new PackageNames(box.getProject().orElseThrow()).asMap();
        others = packageNames.keySet().stream().flatMap(d -> d.getInterclasses().stream()).filter(i -> i != box)
                .collect(Collectors.groupingBy(Interclass::getName));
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
        for (Diagram diagram : packageNames.keySet()) {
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
        JavaType renamed = type.mapNames(name -> rename(name, user, diagram));
        if (!renamed.equals(type) && renamed.toString().length() > Limits.TYPE_LENGTH) {
            throw new ValidationException("With the new name, the type " + type + " in " + user.getName()
                    + " would be too long.");
        }
        return renamed;
    }

    /**
     * Every name must mean the same class as before. That also concerns other classes: if the box is
     * now called {@code String}, the String of Java needs its full name.
     */
    private String rename(String name, Interclass user, Diagram diagram) {
        if (name.equals(inPackageOfBox(oldName))) {
            return inPackageOfBox(newName);
        }
        if (name.contains(".") || user.getTypeParameters().contains(name)) {
            return name;
        }
        Optional<String> before = meaningOf(name, oldName, diagram);
        if (before.isEmpty() || before.equals(meaningOf(name, newName, diagram))) {
            return name;
        }
        return before.get().equals(THE_BOX) ? nameOfBox(user, diagram) : before.get();
    }

    /** The new name, with the package where the simple name means something else. */
    private String nameOfBox(Interclass user, Diagram diagram) {
        boolean isClear = !user.getTypeParameters().contains(newName)
                && meaningOf(newName, newName, diagram).equals(Optional.of(THE_BOX));
        return isClear ? newName : inPackageOfBox(newName);
    }

    private String inPackageOfBox(String name) {
        return packageNames.get(box.getDiagram()) + "." + name;
    }

    /**
     * The full name of the class that a simple name means in a diagram, or {@link #THE_BOX}. It is
     * empty if the name is unknown or not clear.
     */
    private Optional<String> meaningOf(String name, String nameOfBox, Diagram diagram) {
        List<Interclass> found = new ArrayList<>(others.getOrDefault(name, List.of()));
        if (name.equals(nameOfBox)) {
            found.add(box);
        }
        Optional<Interclass> nearby = found.stream().filter(i -> i.getDiagram() == diagram).findFirst();
        if (nearby.isEmpty() && found.size() > 1) {
            return Optional.empty();
        }
        return nearby.or(() -> found.stream().findFirst())
                .map(i -> i == box ? THE_BOX : packageNames.get(i.getDiagram()) + "." + name)
                .or(() -> JdkTypes.findFullName(name));
    }
}
