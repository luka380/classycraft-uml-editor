package ClassyCrafT.PatternsAndImplementations.AbstractFactory;

import ClassyCrafT.PatternsAndImplementations.Factory.MainFactory;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ClassType;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ConnectionType;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.DiagramElements.Klasa;

public class ComponentFactory extends AbstractFactoryComponent {
    private MainFactory factory = new MainFactory();

    @Override
    public IInterClass createInterClass(ClassType type) {
        switch (type) {
            case ENUM:
                return (InterClass) factory.getFactory(MainFactory.Type.ENUM).create();
            case INTERFACE:
                return (InterClass) factory.getFactory(MainFactory.Type.INTERFACE).create();
            case CLASS:
                return (InterClass) factory.getFactory(MainFactory.Type.CLASS).create();
            default:
                return null;
        }
    }

    @Override
    public IConnection createConnection(InterClass from, InterClass to) {
        Connection connection = (Connection) factory.getFactory(MainFactory.Type.CONNECTION).create();

        connection.from = from;
        connection.to = to;
        return connection;
    }
}
