package ClassyCrafT.PatternsAndImplementations.Composite;

public abstract class AbstractComponent<T> implements Component<T> {
    public T parent = null;
}
