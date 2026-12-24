package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.ValidationException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Which boxes can be connected, and how. The rules are those of Java. */
public final class ConnectionRules {

    private ConnectionRules() {
    }

    /** Checks a connection against the others in its diagram. */
    public static void check(Connection connection, List<Connection> others) {
        switch (connection) {
            case Generalization generalization -> checkGeneralization(generalization, others);
            case Association association -> checkAssociation(association, others);
            default -> checkDependency(connection, others);
        }
        int arguments = connection.getTypeArguments().size();
        if (arguments > 0 && arguments != connection.getTo().getTypeParameters().size()) {
            throw new ValidationException(connection.getTo().getName() + " has "
                    + connection.getTo().getTypeParameters().size() + " type parameters, not " + arguments + ".");
        }
    }

    /**
     * Checks that an edited box still fits the connections of the original.
     *
     * @param connections all connections of the diagram
     */
    public static void checkEdit(Interclass original, Interclass edited, List<Connection> connections) {
        for (Connection connection : connections) {
            if (connection.getFrom() == original && connection instanceof Association association
                    && hasMember(edited, association.getAttributeName())) {
                throw new ValidationException("The connection to " + connection.getTo().getName()
                        + " already adds an attribute named \"" + association.getAttributeName() + "\".");
            }
            int arguments = connection.getTypeArguments().size();
            if (connection.getTo() == original && arguments > 0
                    && arguments != edited.getTypeParameters().size()) {
                throw new ValidationException("The connection from " + connection.getFrom().getName() + " gives "
                        + arguments + " type arguments. Change that connection first.");
            }
        }
    }

    /** Whether a new connection could add an attribute with this name to the box. */
    public static boolean isAttributeNameFree(Interclass from, String name, List<Connection> connections) {
        return !hasMember(from, name) && connections.stream().noneMatch(c -> c instanceof Association other
                && c.getFrom() == from && other.getAttributeName().equals(name));
    }

    private static boolean hasMember(Interclass interclass, String name) {
        return switch (interclass) {
            case UmlClass umlClass -> umlClass.getAttributes().stream().anyMatch(a -> a.getName().equals(name));
            case UmlEnum umlEnum -> umlEnum.getValues().contains(name);
            default -> false;
        };
    }

    private static void checkGeneralization(Generalization connection, List<Connection> others) {
        Interclass from = connection.getFrom();
        Interclass to = connection.getTo();
        if (from == to) {
            throw new ValidationException(from.getName() + " cannot inherit from itself.");
        }
        if (to.getType() == InterclassType.ENUM) {
            throw new ValidationException("Nothing can inherit from the enum " + to.getName() + ".");
        }
        if (from.getType() != InterclassType.CLASS && to.getType() == InterclassType.CLASS) {
            throw new ValidationException("The " + from.getKind() + " " + from.getName()
                    + " can only inherit from an interface.");
        }
        List<Connection> parents = others.stream()
                .filter(c -> c instanceof Generalization && c.getFrom() == from).toList();
        if (parents.stream().anyMatch(c -> c.getTo() == to)) {
            throw new ValidationException(from.getName() + " already inherits from " + to.getName() + ".");
        }
        if (to.getType() == InterclassType.CLASS
                && parents.stream().anyMatch(c -> c.getTo().getType() == InterclassType.CLASS)) {
            throw new ValidationException(from.getName() + " already extends a class. Java allows only one.");
        }
        if (reaches(to, from, others)) {
            throw new ValidationException(to.getName() + " already inherits from " + from.getName()
                    + ", so this connection would close a circle.");
        }
    }

    private static boolean reaches(Interclass start, Interclass target, List<Connection> connections) {
        Map<Interclass, List<Interclass>> parents = connections.stream().filter(Generalization.class::isInstance)
                .collect(Collectors.groupingBy(Connection::getFrom,
                        Collectors.mapping(Connection::getTo, Collectors.toList())));
        Set<Interclass> visited = new HashSet<>();
        Deque<Interclass> open = new ArrayDeque<>(List.of(start));
        while (!open.isEmpty()) {
            Interclass current = open.pop();
            if (current == target) {
                return true;
            }
            if (visited.add(current)) {
                parents.getOrDefault(current, List.of()).forEach(open::push);
            }
        }
        return false;
    }

    private static void checkAssociation(Association connection, List<Connection> others) {
        Interclass from = connection.getFrom();
        String name = connection.getAttributeName();
        if (from.getType() == InterclassType.INTERFACE) {
            throw new ValidationException("The interface " + from.getName()
                    + " cannot hold objects, so the connection must start at a class or enum.");
        }
        if (!isAttributeNameFree(from, name, others)) {
            throw new ValidationException(from.getName() + " already has an attribute named \"" + name + "\".");
        }
    }

    private static void checkDependency(Connection connection, List<Connection> others) {
        if (connection.getFrom() == connection.getTo()) {
            throw new ValidationException("A dependency needs two different elements.");
        }
        if (others.stream().anyMatch(c -> c instanceof Dependency
                && c.getFrom() == connection.getFrom() && c.getTo() == connection.getTo())) {
            throw new ValidationException(connection.getFrom().getName() + " already depends on "
                    + connection.getTo().getName() + ".");
        }
    }
}
