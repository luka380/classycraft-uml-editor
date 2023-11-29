package ClassyCrafT.Patterns.Subscriber_Publisher;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class TransferObject<T> {
    private Publisher<TransferObject<T>, ? extends Subscriber<TransferObject<T>>> from;
    private Event e;
    private List<T> change;

    public TransferObject(Publisher<TransferObject<T>, ? extends Subscriber<TransferObject<T>>> from, Event e, List<T> change) {
        this.from = from;
        this.e = e;
        this.change = change;
    }

    public enum Event {
        ObjectRemoved,
        ObjectAdded,
        ObjectCleaned,
        ObjectCleanAdded,
        ObjectChanged
    }
}
