package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import ClassyCrafT.gui.swing.controller.Serializers.ColorDeserializer;
import ClassyCrafT.gui.swing.controller.Serializers.ColorSerializer;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Setter
@Getter
@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Klasa.class, name = "Klasa"),
        @JsonSubTypes.Type(value = Enum.class, name = "Enum"),
        @JsonSubTypes.Type(value = Connection.class, name = "Connection"),
        @JsonSubTypes.Type(value = InterClass.class, name = "InterClass"),
        @JsonSubTypes.Type(value = Interfejs.class, name = "Interfejs")
})
public abstract class DiagramElement extends CTreeNode implements CNodeI {
    @JsonProperty()
    @JsonSerialize(using = ColorSerializer.class)
    @JsonDeserialize(using = ColorDeserializer.class)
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
    public DiagramElement(@JsonProperty("name") String name, @JsonProperty("paint") Color paint, @JsonProperty("stroke") int stroke, @JsonProperty String description) {
        this(name, paint, stroke, description, null);
    }

    public DiagramElement(String name, Color paint, int stroke, String description, CTreeNode parent) {
        super(name);
        this.parent = parent;
        this.paint = paint;
        this.stroke = stroke;
        this.description = description;
    }

    @Override
    public boolean equals(Object obj) {// not exactly equal but enough
        if (obj instanceof DiagramElement) {
            DiagramElement diagramElement = (DiagramElement) obj;
            return this.name.equals(diagramElement.name) &&
                    this.paint.equals(diagramElement.paint) &&
                    this.stroke == diagramElement.stroke &&
                    this.description.equals(diagramElement.description);
        }
        return false;
    }
}
