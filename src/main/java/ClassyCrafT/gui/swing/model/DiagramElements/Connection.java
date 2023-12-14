package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IConnection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;

public class Connection extends DiagramElement implements IConnection {
    public InterClass from;
    public InterClass to;
    public ConnectionType type;

    public Connection(String name, ConnectionType type) {
        super(name);
        this.type = type;
    }

    @Override
    public Connection Cbuild() {
        return null;
    }

    @Override
    public void build() {

    }
}
