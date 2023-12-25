package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IConnection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

import java.awt.*;

@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class Connection extends DiagramElement implements IConnection {
    @JsonProperty
    public InterClass from;
    @JsonProperty
    public InterClass to;
    @JsonProperty
    public ConnectionType type;

    public Connection(String name, ConnectionType type) {
        super(name);
        this.type = type;
    }

    public Connection(String name, Color paint, int stroke, String description, CTreeNode parent, InterClass from, InterClass to, ConnectionType type) {
        super(name, paint, stroke, description, parent);
        this.from = from;
        this.to = to;
        this.type = type;
    }

    @JsonCreator
    public Connection(@JsonProperty("name") String name,
                      @JsonProperty("paint") Color paint,
                      @JsonProperty("stroke") int stroke,
                      @JsonProperty("description") String description,
                      @JsonProperty("from") InterClass from,
                      @JsonProperty("to") InterClass to,
                      @JsonProperty("type") ConnectionType type) {
        this(name, paint, stroke, description, null, from, to, type);
    }

    public Connection(Connection connection) {//NOT A DEEP COPY BUT NOT NEEDED EITHER
        super(connection.name, connection.getPaint(), connection.getStroke(), connection.getDescription(), null);
        this.from = connection.from;
        this.to = connection.to;
        this.type = connection.type;
    }

    @Override
    public Connection Cbuild() {
        return null;
    }

    @Override
    public void build() {

    }
}
