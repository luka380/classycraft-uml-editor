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
public class Interfejs extends InterClass {

    private List<Metod> listOfMethods;

    public Interfejs(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<Metod> listOfMethods) {
        super(name, paint, stroke, description, parent, size, position, visibility);
        this.listOfMethods = listOfMethods;
    }

    public Interfejs(Interfejs i) {
        super(i.getName(), i.getPaint(), i.getStroke(), "", null, new Dimension(i.getSize()), new Point(i.getPosition()), i.getVisibility());
        listOfMethods = new ArrayList<>();
        for (Metod m : i.listOfMethods) {
            listOfMethods.add(new Metod(m));
        }
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }
}
