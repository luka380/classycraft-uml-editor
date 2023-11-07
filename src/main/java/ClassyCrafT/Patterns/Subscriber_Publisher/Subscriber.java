package ClassyCrafT.Patterns.Subscriber_Publisher;

public interface Subscriber <T> {
    void update(T message);
}
