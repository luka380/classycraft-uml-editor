package io.github.luka380.classycraft.repository.factory;

import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Position;

/** Abstract factory pattern: makes the two families of products a diagram consists of. */
public interface ElementFactory {

    Interclass createInterclass(InterclassType type, String name, Position position);

    Connection createConnection(ConnectionType type, Interclass from, Interclass to);
}
