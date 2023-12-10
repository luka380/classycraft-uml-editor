package ClassyCrafT.PatternsAndImplementations.Composite;

import java.util.List;

public interface Component<T> {
    T getParent();

    List<T> getChildren();

    void doSomething();
}
