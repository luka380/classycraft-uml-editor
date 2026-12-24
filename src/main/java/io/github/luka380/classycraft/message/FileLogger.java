package io.github.luka380.classycraft.message;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

/** Appends messages to a file. When the file is full, it is kept once as {@code log.old.txt}. */
public class FileLogger implements Logger {

    static final long MAX_SIZE = 1_000_000;

    private final Path file;
    private boolean failed;

    public FileLogger(Path file) {
        this.file = file;
    }

    @Override
    public void log(Message message) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            if (Files.exists(file) && Files.size(file) > MAX_SIZE) {
                Files.move(file, file.resolveSibling("log.old.txt"), StandardCopyOption.REPLACE_EXISTING);
            }
            Files.writeString(file, message.toLogLine() + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            reportOnce(e);
        }
    }

    /** A full disk must not stop the application, and one report on the console is enough. */
    private void reportOnce(IOException e) {
        if (!failed) {
            failed = true;
            System.err.println("The log file " + file + " cannot be written: " + e);
        }
    }
}
