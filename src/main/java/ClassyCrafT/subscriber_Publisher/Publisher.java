package ClassyCrafT.subscriber_Publisher;

public interface Publisher <T>{
    void updateAll(T message);

    default void publish(T message)
    {
        updateAll(message);
    }

    void addSubscriber(Subscriber<T> subscriber);

    void removeSubscriber(Subscriber<T> subscriber);

    void removeSubscriber(int position);
}
