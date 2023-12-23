package ClassyCrafT.gui.swing.model.DiagramElements;

import ClassyCrafT.PatternsAndImplementations.AbstractFactory.IInterClass;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.awt.*;

@Getter
@Setter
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
}
