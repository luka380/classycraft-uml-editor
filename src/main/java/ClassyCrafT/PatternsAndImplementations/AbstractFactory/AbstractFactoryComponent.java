package ClassyCrafT.PatternsAndImplementations.AbstractFactory;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.ClassType;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;

public abstract class AbstractFactoryComponent {
    public abstract IInterClass createInterClass(ClassType type);

    public abstract IConnection createConnection(InterClass from, InterClass to);
}
