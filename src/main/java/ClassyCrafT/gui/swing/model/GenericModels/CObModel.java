package ClassyCrafT.gui.swing.model.GenericModels;

import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import lombok.Getter;

import java.util.List;

@Getter
public class CObModel<T> extends AbstractPublisher<TransferObject<T>, CObModel.CModelSubscriber<T>> {
    private T object;

    public CObModel(T object) {
        this.object = object;
    }

    protected CObModel() {
        this.object = null;
    }

    public void setObject(T object) {
        this.object = object;
        publish(new TransferObject<>(this, TransferObject.Event.ObjectCleanAdded, object != null ? List.of(object) : null));
    }

    @Override
    public void updateAll(TransferObject<T> passable) {

        for (CObModel.CModelSubscriber<T> sub : subscriberList) {
            sub.update(passable);
        }
    }

    public interface CModelSubscriber<T> extends Subscriber<TransferObject<T>> {
        void update(TransferObject<T> obj);
    }
}
