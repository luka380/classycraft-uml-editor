package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public class Klasa extends InterClass {
    @JsonProperty
    private final List<ClassContent> classContents;

    @JsonCreator
    public Klasa(@JsonProperty("name") String name,
                 @JsonProperty("paint") Color paint,
                 @JsonProperty("stroke") int stroke,
                 @JsonProperty("description") String description,
                 @JsonProperty("size") Dimension size,
                 @JsonProperty("position") Point position,
                 @JsonProperty("visibility") AccessModifiers visibility,
                 @JsonProperty("classContents") List<ClassContent> classContents) {
        this(name, paint, stroke, description, null, size, position, visibility, classContents);
    }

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

    @Override
    public boolean equals(Object obj) {
        if(super.equals(obj)){
            if(obj instanceof Klasa)
            {
                Klasa klasa = (Klasa) obj;
                return this.classContents.equals(klasa.classContents);
            }
        }
        return false;
    }
}
