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
public class Enum extends InterClass {

    @JsonProperty
    private List<String> values;

    public Enum(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility, List<String> values) {
        super(name, paint, stroke, description, parent, size, position, visibility);
        this.values = values;
    }

    @JsonCreator
    public Enum(@JsonProperty("name") String name,
                @JsonProperty("paint") Color paint,
                @JsonProperty("stroke") int stroke,
                @JsonProperty("description") String description,
                @JsonProperty("size") Dimension size,
                @JsonProperty("position") Point position,
                @JsonProperty("visibility") AccessModifiers visibility,
                @JsonProperty("values") List<String> values) {
        this(name, paint, stroke, description, null, size, position, visibility, values);
    }

    public Enum(Enum e) {
        super(e.getName(), e.getPaint(), e.getStroke(), e.getDescription(), null, new Dimension(e.getSize()), new Point(e.getPosition()), e.getVisibility());
        this.values = new ArrayList<>(e.values);
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }

    @Override
    public boolean equals(Object obj) {
        if(super.equals(obj)){
            if(obj instanceof Enum)
            {
                Enum anEnum = (Enum) obj;
                return this.values.equals(anEnum.values);
            }
        }
        return false;
    }
}
