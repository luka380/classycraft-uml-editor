package io.github.luka380.classycraft.message;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.message.LoggerFactory.LoggerType;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MessageTest {

    private static final LocalDateTime NEW_YEAR = LocalDateTime.of(2024, 1, 5, 9, 7);

    @TempDir
    private Path home;

    @Test
    void aLogLineHasTypeTimeAndText() {
        Message message = new Message(MessageType.ERROR, "Node cannot be deleted.", NEW_YEAR);
        assertEquals("[ERROR][05.01.2024. 09:07] Node cannot be deleted.", message.toLogLine());
    }

    /** A project name from a stranger's file must not be able to fake a second entry. */
    @Test
    void aMessageIsAlwaysOneLine() {
        String line = new Message(MessageType.WARNING, "a\n[ERROR] b\r\nc\u001b[31m", NEW_YEAR).toLogLine();
        assertEquals(1, line.lines().count());
        assertFalse(line.contains("\u001b"));
    }

    @ParameterizedTest
    @EnumSource
    void everyEventBecomesAMessage(SystemEvent event) {
        List<Message> messages = new ArrayList<>();
        MessageGenerator generator = new MessageGenerator();
        generator.addSubscriber(messages::add);
        if (event == SystemEvent.CODE_EXPORTED) {
            generator.generate(event, 3, "/folder");
        } else {
            generator.generate(event, "first %s", "second");
        }
        assertEquals(1, messages.size());
        assertEquals(event.getType(), messages.getFirst().type());
    }

    @Test
    void theConsoleLoggerPrints() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        new ConsoleLogger(new PrintStream(out, true, StandardCharsets.UTF_8))
                .update(new Message(MessageType.NOTIFICATION, "Hello", NEW_YEAR));
        assertEquals("[NOTIFICATION][05.01.2024. 09:07] Hello", out.toString(StandardCharsets.UTF_8).strip());
    }

    @Test
    void theFileLoggerAppendsAndKeepsTheFileSmall() throws IOException {
        Path file = home.resolve("new/log.txt");
        Logger logger = new LoggerFactory(file).createLogger(LoggerType.FILE);
        logger.log(new Message(MessageType.NOTIFICATION, "one", NEW_YEAR));
        logger.log(new Message(MessageType.NOTIFICATION, "two", NEW_YEAR));
        assertEquals(2, Files.readAllLines(file).size());
        Files.writeString(file, "x".repeat((int) FileLogger.MAX_SIZE + 1));
        logger.log(new Message(MessageType.NOTIFICATION, "three", NEW_YEAR));
        assertEquals(1, Files.readAllLines(file).size());
        assertTrue(Files.exists(home.resolve("new/log.old.txt")));
    }

    @Test
    void aLogThatCannotBeWrittenDoesNotStopTheApplication() {
        new FileLogger(home).log(new Message(MessageType.NOTIFICATION, "lost", NEW_YEAR));
    }

    @Test
    void theFactoryKnowsBothLoggers() {
        LoggerFactory factory = new LoggerFactory(home.resolve("log.txt"));
        assertInstanceOf(ConsoleLogger.class, factory.createLogger(LoggerType.CONSOLE));
        assertInstanceOf(FileLogger.class, factory.createLogger(LoggerType.FILE));
    }
}
