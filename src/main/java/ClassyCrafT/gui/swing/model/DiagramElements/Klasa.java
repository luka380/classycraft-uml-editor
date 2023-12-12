package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import lombok.Getter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Klasa extends InterClass {

    private final List<ClassContent> classContents;

    public Klasa(String name) {
        super(name);
        classContents = new ArrayList<>();
    }

    public Klasa(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<ClassContent> classContents, String longestString) {
        super(name, paint, stroke, description, parent, size, position, visibility, longestString);
        this.classContents = classContents;
    }

    public Klasa(Klasa k){
        super(k.name, k.getPaint(), k.getStroke(), k.getDescription(), null, new Dimension(k.getSize()), new Point(k.getPosition()), k.getVisibility(), k.longestString);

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
        longestString = k.longestString;
    }

    public void addContent(ClassContent content) {
        classContents.add(content);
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

    public void removeContent(ClassContent content) {
        classContents.remove(content);
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }
}
