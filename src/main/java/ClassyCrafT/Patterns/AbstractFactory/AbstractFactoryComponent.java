package ClassyCrafT.Patterns.AbstractFactory;

public abstract class AbstractFactoryComponent {
    public abstract IInterClass createInterClass();

    public abstract IConnection createConnection();
}
