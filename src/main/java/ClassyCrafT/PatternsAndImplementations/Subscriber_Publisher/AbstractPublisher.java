package ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractPublisher<T, V extends Subscriber<T>> implements Publisher<T, V> {


    @JsonIgnore
    protected List<V> subscriberList = new ArrayList<>();

    @JsonCreator
    public AbstractPublisher() {
    }

    public List<V> getSubscriberList() {
        return subscriberList;
    }

    public void setSubscriberList(List<V> subscriberList) {
        this.subscriberList = subscriberList;
    }

    public void publish(T passable) {
        updateAll(passable);
    }

    @Override
    public void updateAll(T passable) {
        for (V subscriber : subscriberList) {
            subscriber.update(passable);
        }
    }

    @Override
    public void addSubscriber(V subscriber) {
        this.subscriberList.add(subscriber);
    }

    @Override
    public void removeSubscriber(V subscriber) {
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
    public void removeAllSubscribers(List<V> subscribers) {
        subscriberList.removeAll(subscribers);
    }

    @Override
    public void addSubscribers(List<V> subscribers) {
        subscriberList.addAll(subscribers);
    }
}
