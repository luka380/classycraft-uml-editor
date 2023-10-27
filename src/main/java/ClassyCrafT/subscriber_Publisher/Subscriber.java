package ClassyCrafT.subscriber_Publisher;

public interface Subscriber <T> {
    void update(T message);
}
