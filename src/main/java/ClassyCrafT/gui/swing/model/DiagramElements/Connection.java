package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IConnection;

public abstract class Connection extends DiagramElement implements IConnection {
    public InterClass from;
    public InterClass to;

    public Connection(String name) {
        super(name);
    }

    @Override
    public Connection Cbuild() {
        return null;
    }

    @Override
    public void build() {

    }
}
