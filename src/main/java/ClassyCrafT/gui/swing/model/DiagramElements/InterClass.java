package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IInterClass;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
public abstract class InterClass extends DiagramElement implements IInterClass {

    private Dimension size;
    private Point position;
    private AccessModifiers visibility;
    public String longestString = "";

    public InterClass(String name) {
        super(name);
    }

    public InterClass(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, String longestString) {
        super(name, paint, stroke, description, parent);
        this.size = size;
        this.position = position;
        this.visibility = visibility;
        this.longestString = longestString;
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }

    @Override
    public void build() {
    }
}
