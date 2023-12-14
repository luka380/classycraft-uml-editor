package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Enum extends InterClass {

    private List<String> values;

    public Enum(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<String> values) {
        super(name, paint, stroke, description, parent, size, position, visibility);
        this.values = values;
    }

    public Enum(Enum e) {
        super(e.getName(), e.getPaint(), e.getStroke(), e.getDescription(), null, new Dimension(e.getSize()), new Point(e.getPosition()), e.getVisibility());
        this.values = new ArrayList<>(e.values);
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }
}
