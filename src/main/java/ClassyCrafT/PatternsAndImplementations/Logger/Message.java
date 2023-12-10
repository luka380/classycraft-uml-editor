package ClassyCrafT.PatternsAndImplementations.Logger;

import java.util.Date;

public class Message {
    public Type type;
    public Exception exception;

    public String message;

    public Date dateStamp;

    public Message(Type type, Exception exception, Date dateStamp) {
        this.type = type;
        this.exception = exception;
        this.dateStamp = dateStamp;
    }

    public Message(Type type, String message, Date dateStamp) {
        this.type = type;
        this.message = message;
        this.dateStamp = dateStamp;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Message))
            return false;
        Message m = (Message) obj;
        return type.equals(m.type) && message.equals(m.message) && dateStamp.equals(m.dateStamp);
    }

    @Override
    public String toString() {
        if (exception == null)
            return "[" + this.type + "] " + " [" + dateStamp + "] " + message + "\n";
        else
            return "[" + this.type + "] " + " [" + dateStamp + "] " + exception.getMessage() + " " + exception.getCause() + "\n";
    }

    public enum Type {
        ERROR,
        INFO,
        ALERT,
        WARNING,
        NOTIFICATION
    }
}
