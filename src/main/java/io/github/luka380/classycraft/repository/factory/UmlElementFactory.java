package io.github.luka380.classycraft.repository.factory;

import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;
import io.github.luka380.classycraft.repository.element.Aggregation;
import io.github.luka380.classycraft.repository.element.Composition;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Dependency;
import io.github.luka380.classycraft.repository.element.Generalization;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.UmlInterface;

/** Makes the elements of a UML class diagram. */
public class UmlElementFactory implements ElementFactory {

    @Override
    public Interclass createInterclass(InterclassType type, String name, Position position) {
        return switch (type) {
            case CLASS -> new UmlClass(name, position);
            case INTERFACE -> new UmlInterface(name, position);
            case ENUM -> new UmlEnum(name, position);
        };
    }

    @Override
    public Connection createConnection(ConnectionType type, Interclass from, Interclass to) {
        return switch (type) {
            case AGGREGATION -> new Aggregation(from, to, suggestAttributeName(to));
            case COMPOSITION -> new Composition(from, to, suggestAttributeName(to));
            case DEPENDENCY -> new Dependency(from, to);
            case GENERALIZATION -> new Generalization(from, to);
        };
    }

    /** {@code OrderLine} becomes {@code orderLine}; {@code Default} becomes {@code defaultObject}. */
    private static String suggestAttributeName(Interclass target) {
        String name = target.getName();
        String suggestion = Character.toLowerCase(name.charAt(0)) + name.substring(1);
        try {
            return Names.requireIdentifier(suggestion, "attribute");
        } catch (ValidationException keyword) {
            return suggestion + "Object";
        }
    }
}
