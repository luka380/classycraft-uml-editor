package ClassyCrafT.Patterns.Composite;

public abstract class AbstractComponent<T> implements Component<T> {
    public T parent = null;
}
