package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.Patterns.AbstractFactory.IConnection;

public abstract class Connection extends DiagramElement implements IConnection {
    public InterClass from;
    public InterClass to;

    public Connection(String name) {
        super(name);
    }
}
