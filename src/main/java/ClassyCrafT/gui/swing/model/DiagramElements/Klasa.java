package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Klasa extends InterClass {
    @JsonProperty
    private final List<ClassContent> classContents;

    @JsonCreator
    public Klasa(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<ClassContent> classContents) {
        super(name, paint, stroke, description, parent, size, position, visibility);
        this.classContents = classContents;
    }

    public Klasa(Klasa k) {
        super(k.name, k.getPaint(), k.getStroke(), k.getDescription(), null, new Dimension(k.getSize()), new Point(k.getPosition()), k.getVisibility());

        classContents = new ArrayList<>();
        for (ClassContent cc : k.classContents) {
            if (cc instanceof Metod) {
                Metod m = (Metod) cc;
                classContents.add(new Metod(m));
            } else {
                Atribut a = (Atribut) cc;
                classContents.add(new Atribut(a));
            }
        }
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }

    public void addContent(ClassContent content) {
        addContent(classContents.size(), content);
    }

    public void addContent(int index, ClassContent content) {
        classContents.add(index, content);
        classContents.sort((a, b) -> {
            if (a instanceof Atribut && b instanceof Atribut || a instanceof Metod && b instanceof Metod)
                return 0;
            if (a instanceof Atribut)
                return -1;
            if (a instanceof Metod)
                return 1;
            return 0;
        });
    }
}
