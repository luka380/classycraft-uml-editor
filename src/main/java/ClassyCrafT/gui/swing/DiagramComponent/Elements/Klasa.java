package ClassyCrafT.gui.swing.DiagramComponent.Elements;

import ClassyCrafT.gui.swing.DiagramComponent.Elements.Enums.Atribut;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Klasa extends InterClass {

    private final List<ClassContent> classContents;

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
    public InterClass build() {
        return null;
    }

    public static class ElementBuilder extends InterClass.ElementBuilder {

    }
}
