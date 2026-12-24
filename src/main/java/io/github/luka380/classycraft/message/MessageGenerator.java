package io.github.luka380.classycraft.message;

import io.github.luka380.classycraft.observer.Publisher;
import java.time.LocalDateTime;

/** Turns events into messages and publishes them to the loggers and the window. */
public class MessageGenerator extends Publisher<Message> {

    /** @param details the values for the placeholders in the text of the event */
    public void generate(SystemEvent event, Object... details) {
        publish(new Message(event.getType(), event.format(details), LocalDateTime.now()));
    }
}
