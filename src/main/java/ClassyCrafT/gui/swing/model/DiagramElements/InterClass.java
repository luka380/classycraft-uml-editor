package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IInterClass;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
public abstract class InterClass extends DiagramElement implements IInterClass {

    private Dimension size;
    private Point position;
    private boolean visibility;

    public InterClass(String name) {
        super(name);
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }

    @Override
    public void build() {

    }
}
