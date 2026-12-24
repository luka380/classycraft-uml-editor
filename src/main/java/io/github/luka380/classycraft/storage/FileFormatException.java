package io.github.luka380.classycraft.storage;

import java.io.IOException;

/** A file is damaged or was not made by ClassyCraft. The message is written for the user. */
public class FileFormatException extends IOException {

    public FileFormatException(String message) {
        super(message);
    }
}
