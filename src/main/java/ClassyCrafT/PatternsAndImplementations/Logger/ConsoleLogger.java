package ClassyCrafT.PatternsAndImplementations.Logger;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;

import java.util.Date;

public class ConsoleLogger implements Logger<Message>, Subscriber<Message> {
    @Override
    public void log(Message message) {
        System.out.print(convertToText(message));
    }

    @Override
    public String convertToText(Message passable) {
        String notification = "";

        if (passable.type == Message.Type.ERROR || passable.type == Message.Type.ALERT)
            notification = "\u001B[31m" + passable.type.name() + "\u001B[0m";
        else if (passable.type == Message.Type.NOTIFICATION || passable.type == Message.Type.INFO)
            notification = "\u001B[37m" + passable.type.name() + "\u001B[0m";
        else if (passable.type == Message.Type.WARNING)
            notification = "\u001B[33m" + passable.type.name() + "\u001B[0m";


        if (passable.exception == null)
            return "[" + notification + "] " + " [" + new Date() + "] " + passable.message + "\n";
        else
            return "[" + notification + "] " + " [" + new Date() + "] " + passable.exception.getMessage() + " " + passable.exception.getCause() + "\n";
    }

    @Override
    public void update(Message message) {
        log(message);
    }
}
