package ClassyCrafT.gui.swing.model.DiagramElements;

import lombok.Getter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
public class Klasa extends InterClass{

    private List<ClassContent> classContents;

    public Klasa(String name) {
        super(name);
        classContents = new ArrayList<>();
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

    public static Klasa copy(Klasa k){
        Klasa r = new Klasa(k.name);
        r.classContents = new ArrayList<>(k.classContents);
        r.parent = k.parent;
        r.setSize(k.getSize());
        r.setPosition(k.getPosition());
        r.setPaint(k.getPaint());
        r.setStroke(k.getStroke());
        r.setVisibility(k.isVisibility());
        r.setDescription(k.getDescription());
        return r;
    }
}
