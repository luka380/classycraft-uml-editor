package io.github.luka380.classycraft.message;

import io.github.luka380.classycraft.observer.Subscriber;

/** Writes every message somewhere. */
public interface Logger extends Subscriber<Message> {

    void log(Message message);

    @Override
    default void update(Message message) {
        log(message);
    }
}
