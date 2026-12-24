package io.github.luka380.classycraft.observer;

import java.util.ArrayList;
import java.util.List;

/** Observer pattern: base class of everything that can be watched. */
public abstract class Publisher<T> {

    private final List<Subscriber<? super T>> subscribers = new ArrayList<>();

    public void addSubscriber(Subscriber<? super T> subscriber) {
        subscribers.add(subscriber);
    }

    public void removeSubscriber(Subscriber<? super T> subscriber) {
        subscribers.remove(subscriber);
    }

    /** Works on a copy of the list, because a subscriber may unsubscribe while it is being told. */
    protected void publish(T event) {
        List.copyOf(subscribers).forEach(subscriber -> subscriber.update(event));
    }
}
