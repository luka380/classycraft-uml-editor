package ClassyCrafT.gui.swing.model.GenericModels;

import ClassyCrafT.Patterns.Subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.List;

public class CObservableListModel<T> extends AbstractPublisher<TransferObject<T>, CObservableListModel.CListModelSubscriber<T>> {

    private List<T> tabCons;

    public CObservableListModel() {
        this.tabCons = new ArrayList<>();
    }

    public Enumeration<T> getTabCons() {
        return new CEnumeration<>(tabCons);
    }

    public void setTabCons(List<T> tabCons) {
        this.tabCons = tabCons;
        publish(new TransferObject<>(this, TransferObject.Event.ObjectCleanAdded, tabCons));
    }

    public void addTab(T tab) {
        this.tabCons.add(tab);
        publish(new TransferObject<>(this, TransferObject.Event.ObjectAdded, List.of(tab)));
    }

    public void addAllTabs(List<T> tabs) {
        this.tabCons.addAll(tabs);
        publish(new TransferObject<>(this, TransferObject.Event.ObjectAdded, tabs));
    }

    public void removeTab(T tab) {
        this.tabCons.remove(tab);
        publish(new TransferObject<>(this, TransferObject.Event.ObjectRemoved, List.of(tab)));
    }

    public void removeAllTabs(List<T> tabs) {
        this.tabCons.removeAll(tabs);
        publish(new TransferObject<>(this, TransferObject.Event.ObjectRemoved, tabs));
    }

    public void replaceTab(T oldTab, T newTab) {
        this.tabCons.remove(oldTab);
        this.tabCons.add(newTab);
        publish(new TransferObject<>(this, TransferObject.Event.ObjectRemoved, List.of(oldTab)));
        publish(new TransferObject<>(this, TransferObject.Event.ObjectAdded, List.of(newTab)));
    }

    @Override
    public void updateAll(TransferObject<T> passable) {
        switch (passable.getE()) {

            case ObjectRemoved:
                for (CListModelSubscriber<T> sub : subscriberList) {
                    sub.objectRemoved(passable);
                    genUpdate(passable, sub);
                }
                return;
            case ObjectAdded:
                for (CListModelSubscriber<T> sub : subscriberList) {
                    sub.objectAdded(passable);
                    genUpdate(passable, sub);
                }
                return;
            case ObjectCleaned:
                for (CListModelSubscriber<T> sub : subscriberList) {
                    sub.ListCleaned(passable);
                    genUpdate(passable, sub);
                }
                return;
            case ObjectCleanAdded:
                for (CListModelSubscriber<T> sub : subscriberList) {
                    sub.ListCleaned(passable);
                    sub.objectAdded(passable);
                    genUpdate(passable, sub);
                }
        }
    }

    private void genUpdate(TransferObject<T> passable, CListModelSubscriber<T> sub) {
        sub.update(new TransferObject<>(passable.getFrom(), passable.getE(), tabCons));
    }

    public interface CListModelSubscriber<T> extends Subscriber<TransferObject<T>> {
        void ListCleaned(TransferObject<T> obj);

        void objectAdded(TransferObject<T> obj);

        void objectRemoved(TransferObject<T> obj);

    }

    private static class CEnumeration<V> implements Enumeration<V> {

        private final V[] array;
        private final int size;
        private int index;

        public CEnumeration(List<V> list) {
            if (list == null)
                throw new IllegalArgumentException();

            size = list.size();
            array = (V[]) Arrays.copyOf(list.toArray(), size);
            index = 0;
        }

        @Override
        public boolean hasMoreElements() {
            return index < size;
        }

        @Override
        public V nextElement() {
            return array[index++];
        }
    }

    public static abstract class CListModelSubscriberAdapter<T> implements CListModelSubscriber<T> {

        @Override
        public void ListCleaned(TransferObject<T> obj) {
        }

        @Override
        public void objectAdded(TransferObject<T> obj) {
        }

        @Override
        public void objectRemoved(TransferObject<T> obj) {
        }

        @Override
        public void update(TransferObject<T> obj) {
        }
    }
}
