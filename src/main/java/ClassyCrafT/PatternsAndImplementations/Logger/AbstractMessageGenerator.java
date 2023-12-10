package ClassyCrafT.PatternsAndImplementations.Logger;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;

import java.util.List;

public abstract class AbstractMessageGenerator<T> extends AbstractPublisher<T, Subscriber<T>> implements MessageGenerator<T> {
    public AbstractMessageGenerator(Subscriber<T>... subs) {
        this.addSubscribers(List.of(subs));
    }

    public AbstractMessageGenerator() {
    }

    @Override
    public abstract T generate(Object... objects);
}