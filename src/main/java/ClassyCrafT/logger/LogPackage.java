package ClassyCrafT.logger;

import java.util.Date;

public class LogPackage {
    public NotificationType notificationType;
    public Exception exception;

    public LogPackage(NotificationType notificationType, Exception exception) {
        this.notificationType = notificationType;
        this.exception = exception;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);
    }

    @Override
    public String toString() {
        return "[" + notificationType.name() + "] " +  " [" + new Date().toString() + "] " + exception.getMessage() + "\n";
    }
}
