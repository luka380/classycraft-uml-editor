package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;
import ClassyCrafT.Patterns.Subscriber_Publisher.Publisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.DiagramComponent.Elements.DiagramElement;

import java.util.ArrayList;
import java.util.List;

public class CDiagram extends CTreeNodeComposite implements CJTreeNodeInt, Publisher<DiagramElement, Subscriber<DiagramElement>> {

    List<Subscriber<DiagramElement>> subscribers = new ArrayList<>();

    public CDiagram(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CDiagram))
            return false;

        if (!this.children.equals(((CDiagram) obj).children))
            return false;

        return this.name.equals(((CDiagram) obj).name);
    }

    @Override
    public void build() {

    }

    @Override
    public void updateAll(DiagramElement message) {
        this.subscribers.forEach(s -> s.update(message));
    }

    @Override
    public void addSubscriber(Subscriber<DiagramElement> subscriber) {
        this.subscribers.add(subscriber);
    }

    @Override
    public void removeSubscriber(Subscriber<DiagramElement> subscriber) {
        this.subscribers.remove(subscriber);
    }

    @Override
    public void removeSubscriber(int position) {
        if (position > this.subscribers.size())
            throw new IndexOutOfBoundsException("index is not right");
        this.subscribers.remove(position);
    }

    @Override
    public void removeAllSubscribers() {
        this.subscribers.clear();
    }

    @Override
    public void removeAllSubscribers(List<Subscriber<DiagramElement>> subscribers) {
        this.subscribers.removeAll(subscribers);
    }

    @Override
    public void addChild(CTreeNode node) {
        if (children.contains(node))
            return;
        children.add(node);
        node.parent = this;
        updateAll((DiagramElement) node);
    }

    @Override
    public void removeChild(CTreeNode node) {
        if (!children.isEmpty()) {
            children.remove(node);
            node.parent = null;
            updateAll((DiagramElement) node);
        }
    }

}
