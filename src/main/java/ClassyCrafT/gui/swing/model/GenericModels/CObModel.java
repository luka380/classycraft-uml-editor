package ClassyCrafT.gui.swing.model.GenericModels;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;

public class CObModel<T> extends AbstractPublisher<T, Subscriber<T>> {
    private T object;

    public CObModel(T object) {
        this.object = object;
    }

    public T getObject() {
        return object;
    }

    public void setObject(T object) {
        this.object = object;
        publish(object);
    }

    @Override
    public void updateAll(T passable) {

        for (Subscriber<T> sub : subscriberList) {
            sub.update(passable);
        }
    }
}
