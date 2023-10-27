package ClassyCrafT.logger;

import ClassyCrafT.subscriber_Publisher.Subscriber;

public class ConsoleLogger implements Logger<LogPackage>, Subscriber<LogPackage> {
    @Override
    public void log(LogPackage logPackage) {
        System.out.println(logPackage.toString());
    }

    @Override
    public void update(LogPackage message) {
        log(message);
    }
}
