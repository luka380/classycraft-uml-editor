package ClassyCrafT.PatternsAndImplementations.Logger;

public interface Logger<T> {
    default void log(T passable) {
        System.out.println(convertToText(passable));
    }

    String convertToText(T passable);
}
