package ClassyCrafT.Patterns.Subscriber_Publisher;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractPublisher <T> implements Publisher<T>{

    private List<Subscriber<T>> subscriberList = new ArrayList<>();

    public List<Subscriber<T>> getSubscriberList() {
        return subscriberList;
    }

    public void setSubscriberList(List<Subscriber<T>> subscriberList) {
        this.subscriberList = subscriberList;
    }

    public void publish(T passable)
    {
        updateAll(passable);
    }
    @Override
    public void updateAll(T passable) {
        for (Subscriber<T> subscriber : subscriberList) {
            subscriber.update(passable);
        }
    }

    @Override
    public void addSubscriber(Subscriber<T> subscriber) {
        this.subscriberList.add(subscriber);
    }

    @Override
    public void removeSubscriber(Subscriber<T> subscriber) {
        this.subscriberList.remove(subscriber);
    }

    @Override
    public void removeSubscriber(int position) {
        this.subscriberList.remove(position);
    }

    @Override
    public void removeAllSubscribers() {
        subscriberList.clear();
    }

    @Override
    public void removeAllSubscribers(List<Subscriber<T>> subscribers) {
        subscriberList.removeAll(subscribers);
    }

    @Override
    public void addSubscribers(List<Subscriber<T>> subscribers) {
        subscriberList.addAll(subscribers);
    }
}
