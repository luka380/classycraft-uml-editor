package io.github.luka380.classycraft.repository;

/** The user asked for something the model does not allow. The message is written for the user. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
