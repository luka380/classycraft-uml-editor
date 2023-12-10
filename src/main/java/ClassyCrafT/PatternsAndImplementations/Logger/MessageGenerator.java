package ClassyCrafT.PatternsAndImplementations.Logger;

public interface MessageGenerator<T> {
    T generate(Object... objects);
}
