package ClassyCrafT.PatternsAndImplementations.Logger;

import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileLogger implements Logger<Message>, Subscriber<Message> {

    File file;

    public FileLogger(String fileName) {
        file = new File(fileName);
    }

    @Override
    public void log(Message message) {

        try (FileWriter writer = new FileWriter(file, true)) {
            writer.append(convertToText(message));

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String convertToText(Message passable) {
        return passable.toString();
    }

    @Override
    public void update(Message message) {
        log(message);
    }
}
