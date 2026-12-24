package io.github.luka380.classycraft.message;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Something the user or the log should know. */
public record Message(MessageType type, String text, LocalDateTime time) {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    /** One line for the logs: {@code [TYPE][DATE AND TIME] TEXT}. */
    public String toLogLine() {
        return "[" + type + "][" + time.format(TIME) + "] " + text.replaceAll("\\R", " / ")
                .replaceAll("\\p{Cntrl}", "?");
    }
}
