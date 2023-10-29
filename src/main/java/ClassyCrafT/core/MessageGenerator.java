package ClassyCrafT.core;

import ClassyCrafT.logger.ConsoleLogger;
import ClassyCrafT.logger.FileLogger;
import ClassyCrafT.logger.NotificationType;
import ClassyCrafT.subscriber_Publisher.AbstractPublisher;
import ClassyCrafT.logger.LogPackage;
import ClassyCrafT.subscriber_Publisher.Publisher;
import ClassyCrafT.subscriber_Publisher.SimplePublisher;
import ClassyCrafT.subscriber_Publisher.Subscriber;

public class MessageGenerator{
    Publisher<LogPackage> publisher = new SimplePublisher<>();

    public MessageGenerator() {
        publisher.addSubscriber(new FileLogger("log.txt"));
        publisher.addSubscriber(new ConsoleLogger());
        publisher.addSubscriber(ApplicationFramework.getInstance());
    }

    public void publishException(Exception e){
        publisher.publish(new LogPackage(NotificationType.NOTIFICATION, e));
    }
}
