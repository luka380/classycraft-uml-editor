package io.github.luka380.classycraft.repository;

import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionRules;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.util.Collection;
import java.util.List;

/** A class diagram: classes, interfaces and enums with the connections between them. */
public class Diagram extends ClassyNodeComposite {

    private String description = "";

    public Diagram(String name) {
        super(name);
    }

    @Override
    public String getKind() {
        return "diagram";
    }

    @Override
    public boolean accepts(ClassyNode child) {
        return child instanceof DiagramElement;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = Names.requireDescription(description);
        publishChange();
    }

    public List<DiagramElement> getElements() {
        return getChildren().stream().map(DiagramElement.class::cast).toList();
    }

    public List<Interclass> getInterclasses() {
        return getChildren().stream().filter(Interclass.class::isInstance).map(Interclass.class::cast).toList();
    }

    public List<Connection> getConnections() {
        return getChildren().stream().filter(Connection.class::isInstance).map(Connection.class::cast).toList();
    }

    /** The connections that start or end at one of the given elements. */
    public List<Connection> getConnectionsOf(Collection<? extends DiagramElement> elements) {
        return getConnections().stream()
                .filter(c -> elements.contains(c.getFrom()) || elements.contains(c.getTo())).toList();
    }

    /**
     * Checks that a connection makes sense next to the others.
     *
     * @param replaced a connection that the new one takes the place of, or {@code null}
     */
    public void requireAllowed(Connection connection, Connection replaced) {
        ConnectionRules.check(connection, getConnections().stream().filter(c -> c != replaced).toList());
    }

    /** Checks that an element of this diagram can take over the values of an edited copy. */
    public void requireAllowedEdit(DiagramElement original, DiagramElement edited) {
        original.requireFreeName(edited.getName());
        if (edited instanceof Connection connection) {
            requireAllowed(connection, (Connection) original);
        } else {
            ConnectionRules.checkEdit((Interclass) original, (Interclass) edited, getConnections());
        }
    }
}
