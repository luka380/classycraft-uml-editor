package io.github.luka380.classycraft.observer;

/** Observer pattern: receives what a {@link Publisher} announces. */
@FunctionalInterface
public interface Subscriber<T> {

    void update(T event);
}
