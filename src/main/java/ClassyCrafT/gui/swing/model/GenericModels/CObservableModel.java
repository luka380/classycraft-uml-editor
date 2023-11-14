package ClassyCrafT.gui.swing.model.GenericModels;

import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;

import java.util.List;

public class CObservableModel<T> extends AbstractPublisher<TransferObject<T>, CObservableModel.CModelSubscriber<T>> {
    private T object;

    public CObservableModel(T object) {
        this.object = object;
    }

    protected CObservableModel() {
        this.object = null;
    }

    public T getObject() {
        return object;
    }

    public void setObject(T object) {
        this.object = object;
        publish(new TransferObject<>(this, TransferObject.Event.ObjectCleanAdded, List.of(object)));
    }

    @Override
    public void updateAll(TransferObject<T> passable) {
        switch (passable.getE()) {

            case ObjectRemoved:
                return;
            case ObjectAdded:
                return;
            case ObjectCleaned:
                return;
            case ObjectCleanAdded:
                for (CObservableModel.CModelSubscriber<T> sub : subscriberList) {
                    sub.objectSet(passable);
                    genUpdate(passable, sub);
                }
        }
    }

    private void genUpdate(TransferObject<T> passable, CObservableModel.CModelSubscriber<T> sub) {
        sub.update(new TransferObject<>(passable.getFrom(), passable.getE(), List.of(object)));
    }

    public interface CModelSubscriber<T> extends Subscriber<TransferObject<T>> {
        void objectSet(TransferObject<T> obj);
    }

    public static abstract class CModelSubscriberAdapter<T> implements CObservableModel.CModelSubscriber<T> {
        @Override
        public void update(TransferObject<T> obj) {
        }

        @Override
        public void objectSet(TransferObject<T> obj) {
        }
    }
}
