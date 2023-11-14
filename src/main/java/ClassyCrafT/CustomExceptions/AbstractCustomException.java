package ClassyCrafT.CustomExceptions;

import ClassyCrafT.Logger.AbstractMessageGenerator;
import ClassyCrafT.Logger.Message;
import ClassyCrafT.gui.swing.controller.Utils;

import java.util.Date;

public abstract class AbstractCustomException extends RuntimeException {

    AbstractMessageGenerator<Message> mg = Utils.getMessageGenerator();

    public AbstractCustomException() {
        super();
        mg.publish(new Message(Message.Type.ERROR, "Unknown error", new Date()));
    }

    public AbstractCustomException(String message) {
        super(message);
        mg.publish(new Message(Message.Type.ERROR, message, new Date()));
    }

    public AbstractCustomException(String message, Throwable cause) {
        super(message, cause);
        mg.publish(new Message(Message.Type.ERROR, message + cause.getMessage(), new Date()));
    }

    public AbstractCustomException(Throwable cause) {
        super(cause);
        mg.publish(new Message(Message.Type.ERROR, cause.getMessage(), new Date()));
    }

    protected AbstractCustomException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
        mg.publish(new Message(Message.Type.ERROR, message + cause.getMessage(), new Date()));
    }
}
