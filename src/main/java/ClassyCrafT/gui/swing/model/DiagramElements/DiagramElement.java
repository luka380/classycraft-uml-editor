package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import ClassyCrafT.gui.swing.controller.Serializers.PaintSerializer;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Setter
@Getter
public abstract class DiagramElement extends CTreeNode implements CNodeI {
    @JsonProperty()
    @JsonSerialize(using = PaintSerializer.class)
    private Color paint;
    @JsonProperty
    private int stroke;
    @JsonProperty
    private String description;

    public DiagramElement(String name) {
        super(name);
        stroke = 5;
        paint = Color.BLACK;
    }

    @JsonCreator
    public DiagramElement(String name, Color paint, int stroke, String description, CTreeNode parent) {
        super(name);
        this.parent = parent;
        this.paint = paint;
        this.stroke = stroke;
        this.description = description;
    }
}
