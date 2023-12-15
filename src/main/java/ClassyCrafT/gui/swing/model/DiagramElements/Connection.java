package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IConnection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;

import java.awt.*;

public class Connection extends DiagramElement implements IConnection {
    public InterClass from;
    public InterClass to;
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
