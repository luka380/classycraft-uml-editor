package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Setter
@Getter
public abstract class DiagramElement extends CTreeNode implements CNodeI {

    private Color paint;
    private int stroke;
    private String description;

    public DiagramElement(String name) {
        super(name);

        stroke = 5;
        paint = Color.BLACK;
    }
}
