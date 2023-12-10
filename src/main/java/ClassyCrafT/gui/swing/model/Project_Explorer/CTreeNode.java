package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;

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