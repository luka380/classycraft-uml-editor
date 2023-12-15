package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.PatternsAndImplementations.Logger.ConsoleLogger;
import ClassyCrafT.PatternsAndImplementations.Logger.FileLogger;
import ClassyCrafT.PatternsAndImplementations.Logger.Message;
import ClassyCrafT.PatternsAndImplementations.Logger.SystemMessageGenerator;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.Settings;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.util.Date;
import java.util.Properties;

public class Utils {
    private static SystemMessageGenerator msggen;

    public static SystemMessageGenerator getMessageGenerator() {
        if (msggen == null) {
            msggen = new SystemMessageGenerator();
            msggen.addSubscriber(new FileLogger("log.txt"));
            msggen.addSubscriber(new ConsoleLogger());
            msggen.addSubscriber(ApplicationFramework.getInstance());
        }
        return msggen;
    }

    public static void publishActionImpossible() {
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "This action is not possible for selected component", new Date()));
    }

    public static void publishActionImpossible(String additionalText) {
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "This action is not possible for selected component " + additionalText, new Date()));
    }

    public static void publishNameAlreadyUsed() {
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "The name is already in use", new Date()));
    }

    public static ImageIcon getImage(String location) {
        URL ImageURL = Utils.class.getResource(location);

        if (ImageURL == null)
            getMessageGenerator().publish(new Message(Message.Type.ERROR, "Image could not be loaded from " + location, new Date()));
//        else
//            getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Image got from " + location, new Date()));

        return new ImageIcon(ImageURL);
    }

    public static ImageIcon scaleImage(ImageIcon image, int width, int height) {
        return new ImageIcon(image.getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT));
    }

    public static ImageIcon getAndScale(String location, int width, int height) {
        return scaleImage(getImage(location), width, height);
    }

    public static File getFile(String location) {
        File file = new File(location);

        if (!file.exists())
            getMessageGenerator().publish(new Message(Message.Type.ERROR, "File could not be loaded from " + location, new Date()));
        else
            getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "CFile got from " + location, new Date()));

        return file;
    }

    public static Settings loadSettings() {
        Properties properties = new Properties();
        Settings settings = new Settings();

        try {
            properties.load(new FileInputStream("src/main/java/ClassyCrafT/config.properties"));
        } catch (IOException e) {
            getMessageGenerator().publish(new Message(Message.Type.ERROR, "config.properties file cannot be found, file could not be found at src/main/java/ClassyCrafT/config.properties", new Date()));
        }

        for (String key : properties.stringPropertyNames()) {
            String value = properties.getProperty(key);

            try {
                Field f = Settings.class.getDeclaredField(key);
                if (value.equals("true") || value.equals("false"))
                    f.setBoolean(settings, value.equals("true"));
                else
                    f.set(settings, value);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                //ignore
            }
        }
        return settings;
    }

    public static void saveSettings(Settings settings) {
        Properties properties = new Properties();

        try {
            properties.load(new FileInputStream("src/main/java/ClassyCrafT/config.properties"));
            properties.clear();
        } catch (IOException e) {
            getMessageGenerator().publish(new Message(Message.Type.ERROR, "config.properties file cannot be found, file could not be found at src/main/java/ClassyCrafT/config.properties", new Date()));
        }

        for (Field key : settings.getClass().getFields()) {
            key.setAccessible(true);
            try {
                String name = key.getName();
                String value = key.get(settings).toString();
                properties.setProperty(name, value);
                properties.store(new FileWriter("src/main/java/ClassyCrafT/config.properties", false), null);
            } catch (IllegalAccessException | IOException e) {
            }
            key.setAccessible(false);
        }
    }
}
