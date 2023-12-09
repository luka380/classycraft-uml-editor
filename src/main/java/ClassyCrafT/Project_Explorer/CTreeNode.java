package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;
import lombok.Getter;

@Getter
public abstract class CTreeNode extends AbstractPublisher<CTreeNodeEvent, Subscriber<CTreeNodeEvent>> {

    protected String name;
    protected CTreeNode parent;

    public CTreeNode(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    public void setName(String newName) {
        updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeValueChanged, newName));
        this.name = newName;
    }
}