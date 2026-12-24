package io.github.luka380.classycraft;

import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.FakeDialogs;
import io.github.luka380.classycraft.controller.FileController;
import io.github.luka380.classycraft.controller.Printer;
import io.github.luka380.classycraft.controller.ProjectController;
import io.github.luka380.classycraft.export.DiagramPage;
import io.github.luka380.classycraft.message.Message;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.MessageType;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.factory.UmlElementFactory;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.Settings;
import io.github.luka380.classycraft.storage.Snapshot;
import io.github.luka380.classycraft.storage.TemplateGallery;
import java.awt.print.PrinterException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** The application without its window: real controllers and files, but a scripted user. */
public class TestApp {

    /** A printer that remembers its jobs. */
    public static class FakePrinter implements Printer {

        public boolean available = true;
        public boolean broken;
        public String reason = "Out of paper";
        public final List<String> jobs = new ArrayList<>();

        @Override
        public boolean isAvailable() {
            return available;
        }

        @Override
        public boolean print(String jobName, DiagramPage page) throws PrinterException {
            if (broken) {
                throw new PrinterException(reason);
            }
            return jobs.add(jobName);
        }
    }

    public final ProjectExplorer explorer = new ProjectExplorer();
    public final CommandManager commands = new CommandManager();
    public final MessageGenerator messageGenerator = new MessageGenerator();
    public final List<Message> messages = new ArrayList<>();
    public final FakeDialogs dialogs = new FakeDialogs();
    public final FakePrinter printer = new FakePrinter();
    public final Settings settings;
    public final TemplateGallery gallery;
    public final ProjectController projects;
    public final DiagramController diagrams;
    public final FileController files;

    public TestApp(Path home) {
        messageGenerator.addSubscriber(messages::add);
        Serializer serializer = new Serializer();
        settings = new Settings(home.resolve("settings.properties"));
        gallery = new TemplateGallery(serializer, home.resolve("templates"));
        projects = new ProjectController(commands, messageGenerator, explorer, dialogs, settings, gallery);
        diagrams = new DiagramController(commands, messageGenerator, dialogs, new UmlElementFactory());
        files = new FileController(commands, messageGenerator, explorer, dialogs, printer, settings, serializer,
                gallery, diagrams);
    }

    public TestApp with(ClassyNode... projects) {
        for (ClassyNode project : projects) {
            explorer.addChild(project);
        }
        return this;
    }

    public String snapshot() {
        return Snapshot.of(explorer);
    }

    /** The errors and warnings so far, which are then forgotten. */
    public List<String> takeProblems() {
        List<String> problems = messages.stream().filter(m -> m.type() != MessageType.NOTIFICATION)
                .map(Message::text).toList();
        messages.clear();
        return problems;
    }

    public List<String> takeNotifications() {
        List<String> texts = messages.stream().filter(m -> m.type() == MessageType.NOTIFICATION)
                .map(Message::text).toList();
        messages.clear();
        return texts;
    }

    public void undoAll() {
        while (commands.canUndo()) {
            commands.undo();
        }
    }

    public void redoAll() {
        while (commands.canRedo()) {
            commands.redo();
        }
    }
}
