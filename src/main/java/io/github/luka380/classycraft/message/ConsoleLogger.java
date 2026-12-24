package io.github.luka380.classycraft.message;

import java.io.PrintStream;

/** Writes messages to the console. */
public class ConsoleLogger implements Logger {

    private final PrintStream out;

    public ConsoleLogger(PrintStream out) {
        this.out = out;
    }

    @Override
    public void log(Message message) {
        out.println(message.toLogLine());
    }
}
