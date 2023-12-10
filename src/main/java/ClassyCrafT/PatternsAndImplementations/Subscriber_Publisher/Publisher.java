package ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher;

import java.util.List;

public interface Publisher<T, V extends Subscriber<T>> {
    void updateAll(T message);

    default void publish(T message) {
        updateAll(message);
    }

    void addSubscriber(V subscriber);

    default void addSubscribers(List<V> subscribers) {
        subscribers.forEach(this::addSubscriber);
    }

    void removeSubscriber(V subscriber);

    void removeSubscriber(int position);

    void removeAllSubscribers();

    void removeAllSubscribers(List<V> subscribers);
}
