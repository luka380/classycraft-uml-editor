package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import ClassyCrafT.gui.swing.model.DiagramElements.DiagramElement;
import com.fasterxml.jackson.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

@JsonSerialize
@JsonTypeInfo(use = JsonTypeInfo.Id.CLASS)
@JsonSubTypes({
        @JsonSubTypes.Type(value = CTreeNodeComposite.class, name = "CTreeNodeComposite"),
        @JsonSubTypes.Type(value = CDiagram.class, name = "CDiagram"),
        @JsonSubTypes.Type(value = CPackage.class, name = "CPackage"),
        @JsonSubTypes.Type(value = CProject.class, name = "CProject"),
        @JsonSubTypes.Type(value = DiagramElement.class, name = "DiagramElement"),
})
public abstract class CTreeNode extends AbstractPublisher<CTreeNodeEvent, Subscriber<CTreeNodeEvent>> {
    @JsonProperty
    protected String name;
    @JsonIgnore
    protected CTreeNode parent;

    @JsonCreator
    public CTreeNode(@JsonProperty("name") String name) {
        super();
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    public CTreeNode getParent() {
        return parent;
    }

    public String getName() {
        return name;
    }

    public void setName(String newName) {
        this.name = newName;
        updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeValueChanged, newName));
    }
}