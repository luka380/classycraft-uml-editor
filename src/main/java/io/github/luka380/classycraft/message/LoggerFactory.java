package io.github.luka380.classycraft.message;

import java.nio.file.Path;

/** Simple factory pattern: the one place that knows which loggers exist. */
public class LoggerFactory {

    /** The available loggers. */
    public enum LoggerType {
        CONSOLE,
        FILE
    }

    private final Path logFile;

    public LoggerFactory(Path logFile) {
        this.logFile = logFile;
    }

    public Logger createLogger(LoggerType type) {
        return switch (type) {
            case CONSOLE -> new ConsoleLogger(System.out);
            case FILE -> new FileLogger(logFile);
        };
    }
}
