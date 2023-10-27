package ClassyCrafT.subscriber_Publisher;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractPublisher <T> implements Publisher<T>{
    public List<Subscriber<T>> subscriberList = new ArrayList<>();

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
}
