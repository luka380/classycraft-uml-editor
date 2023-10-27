package ClassyCrafT.logger;

import ClassyCrafT.subscriber_Publisher.Subscriber;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileLogger implements Logger<LogPackage>, Subscriber<LogPackage> {

    File file;
    public FileLogger(String fileName) {
        file = new File(fileName);
    }

    @Override
    public void log(LogPackage logPackage) {

        try(FileWriter writer = new FileWriter(file)){

            writer.write(logPackage.toString());

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(LogPackage message) {
        log(message);
    }
}
