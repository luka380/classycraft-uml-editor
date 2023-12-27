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
public class Interfejs extends InterClass {

    @JsonProperty
    private List<Metod> listOfMethods;

    public Interfejs(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<Metod> listOfMethods) {
        super(name, paint, stroke, description, parent, size, position, visibility);
        this.listOfMethods = listOfMethods;
    }

    @JsonCreator
    public Interfejs(@JsonProperty("name") String name,
                     @JsonProperty("paint") Color paint,
                     @JsonProperty("stroke") int stroke,
                     @JsonProperty("description") String description,
                     @JsonProperty("size") Dimension size,
                     @JsonProperty("position") Point position,
                     @JsonProperty("visibility") AccessModifiers visibility,
                     @JsonProperty("listOfMethods") List<Metod> listOfMethods) {
        this(name, paint, stroke, description, null, size, position, visibility, listOfMethods);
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

    @Override
    public boolean equals(Object obj) {
        if(super.equals(obj)){
            if(obj instanceof Interfejs)
            {
                Interfejs interfejs = (Interfejs) obj;
                return this.listOfMethods.equals(interfejs.listOfMethods);
            }
        }
        return false;
    }
}
