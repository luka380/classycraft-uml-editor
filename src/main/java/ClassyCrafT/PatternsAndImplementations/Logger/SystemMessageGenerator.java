package ClassyCrafT.PatternsAndImplementations.Logger;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.core.ApplicationFramework;

import java.util.Date;

public class SystemMessageGenerator extends AbstractMessageGenerator<Message> {

    public SystemMessageGenerator(Subscriber<Message>... subs) {
        super(subs);
    }

    public SystemMessageGenerator() {
        super();
    }

    @Override
    public Message generate(Object... objects) throws IllegalArgumentException {
        if (objects.length > 3)
            throw new IllegalArgumentException("too many objects");

        if (!(objects[0] instanceof Message.Type) || !(objects[2] instanceof Date) || !((objects[1] instanceof Exception) || (objects[1] instanceof String)))
            throw new IllegalArgumentException("Incompatible types");

        Message.Type type = (Message.Type) objects[0];
        Date date = (Date) objects[2];

        if (objects[1] instanceof Exception)
            return new Message(type, (Exception) objects[1], date);
        else
            return new Message(type, (String) objects[1], date);
    }

    @Override
    public void publish(Message passable) {
        if (!ApplicationFramework.settings.disableNotifications)
            super.publish(passable);
    }
}