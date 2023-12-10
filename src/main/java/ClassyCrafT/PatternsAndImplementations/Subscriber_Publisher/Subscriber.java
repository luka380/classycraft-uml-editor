package ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher;

public interface Subscriber<T> {
    void update(T message);
}
