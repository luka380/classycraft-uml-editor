package io.github.luka380.classycraft.core;

import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.message.LoggerFactory;
import io.github.luka380.classycraft.message.LoggerFactory.LoggerType;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.ClassyRepository;
import io.github.luka380.classycraft.repository.ClassyRepositoryImplementation;
import io.github.luka380.classycraft.repository.factory.ElementFactory;
import io.github.luka380.classycraft.repository.factory.UmlElementFactory;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.Settings;
import io.github.luka380.classycraft.storage.TemplateGallery;
import java.io.IOException;
import java.nio.file.Path;

/** Creates the parts that do not depend on the user interface and holds them together. */
public class ApplicationFramework {

    private final ClassyRepository repository = new ClassyRepositoryImplementation();
    private final CommandManager commandManager = new CommandManager();
    private final MessageGenerator messageGenerator = new MessageGenerator();
    private final ElementFactory elementFactory = new UmlElementFactory();
    private final Serializer serializer = new Serializer();
    private final TemplateGallery templateGallery;
    private final Settings settings;

    /** @param home the folder for settings, templates and the log */
    public ApplicationFramework(Path home) {
        LoggerFactory loggers = new LoggerFactory(home.resolve("log.txt"));
        for (LoggerType type : LoggerType.values()) {
            messageGenerator.addSubscriber(loggers.createLogger(type));
        }
        templateGallery = new TemplateGallery(serializer, home.resolve("templates"));
        settings = new Settings(home.resolve("settings.properties"));
    }

    /** Separate from the constructor, so that the user interface can already show a problem. */
    public void loadSettings() {
        try {
            settings.load();
        } catch (IOException e) {
            messageGenerator.generate(SystemEvent.SETTINGS_FAILED, e.getMessage());
        }
    }

    /** The folder can be changed with a system property or an environment variable, mainly for tests. */
    public static Path defaultHome() {
        String home = System.getProperty("classycraft.home", System.getenv("CLASSYCRAFT_HOME"));
        return home == null || home.isBlank() ? Path.of(System.getProperty("user.home"), ".classycraft")
                : Path.of(home);
    }

    public ClassyRepository getRepository() {
        return repository;
    }

    public CommandManager getCommandManager() {
        return commandManager;
    }

    public MessageGenerator getMessageGenerator() {
        return messageGenerator;
    }

    public ElementFactory getElementFactory() {
        return elementFactory;
    }

    public Serializer getSerializer() {
        return serializer;
    }

    public TemplateGallery getTemplateGallery() {
        return templateGallery;
    }

    public Settings getSettings() {
        return settings;
    }
}
