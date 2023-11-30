package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.Patterns.AbstractFactory.IConnection;

public abstract class Connection extends DiagramElement implements IConnection {
    private InterClass from;
    private InterClass to;

    public Connection(String name) {
        super(name);
    }
}
