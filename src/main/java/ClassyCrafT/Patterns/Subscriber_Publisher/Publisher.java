package ClassyCrafT.Patterns.Subscriber_Publisher;

import java.util.List;

public interface Publisher <T>{
    void updateAll(T message);

    default void publish(T message)
    {
        updateAll(message);
    }

    void addSubscriber(Subscriber<T> subscriber);

    void addSubscribers(List<Subscriber<T>> subscribers);

    void removeSubscriber(Subscriber<T> subscriber);

    void removeSubscriber(int position);

    void removeAllSubscribers();

    void removeAllSubscribers(List<Subscriber<T>> subscribers);
}
