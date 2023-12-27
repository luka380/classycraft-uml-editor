package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IInterClass;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
public abstract class InterClass extends DiagramElement implements IInterClass {

    @JsonProperty
    private Dimension size;
    @JsonProperty
    private Point position;
    @JsonProperty
    private AccessModifiers visibility;

    public InterClass(String name) {
        super(name);
    }

    @JsonCreator
    public InterClass(@JsonProperty("name") String name,
                      @JsonProperty("paint") Color paint,
                      @JsonProperty("stroke") int stroke,
                      @JsonProperty("description") String description,
                      @JsonProperty("size") Dimension size,
                      @JsonProperty("position") Point position,
                      @JsonProperty("visibility") AccessModifiers visibility) {
        this(name, paint, stroke, description, null, size, position, visibility);
    }

    public InterClass(String name, Color paint, int stroke, String description, CTreeNode parent, Dimension size, Point position, AccessModifiers visibility) {
        super(name, paint, stroke, description, parent);
        this.size = size;
        this.position = position;
        this.visibility = visibility;
    }

    @Override
    public InterClass Cbuild() {
        return null;
    }

    @Override
    public void build() {
    }

    public void setPosition(Point newPosition) {
        if (!this.position.equals(newPosition)) {
            this.position = newPosition;
            updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeValueChanged, this));
        }
    }

    public void setSize(Dimension newSize) {
        if (!this.size.equals(newSize)) {
            this.size = newSize;
            updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeValueChanged, this));
        }
    }

    @Override
    public boolean equals(Object obj) {
        if(super.equals(obj)){
            if(obj instanceof InterClass)
            {
                InterClass interClass = (InterClass) obj;
                return this.size.equals(interClass.size) &&
                        this.position.equals(interClass.position) &&
                        this.visibility.equals(interClass.visibility);
            }
        }
        return false;
    }
}
