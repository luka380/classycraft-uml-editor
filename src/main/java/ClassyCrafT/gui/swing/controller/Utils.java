package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.CustomExceptions.ResourceNotFound;
import ClassyCrafT.Logger.ConsoleLogger;
import ClassyCrafT.Logger.FileLogger;
import ClassyCrafT.Logger.Message;
import ClassyCrafT.Logger.SystemMessageGenerator;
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

    public static void publishNameAlreadyUsed() {
        Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "The name is already in use", new Date()));
    }

    public static ImageIcon getImage(String location) {
        URL ImageURL = Utils.class.getResource(location);

        if (ImageURL == null)
            throw new ResourceNotFound("Image could not be found ", new Throwable("Image at " + location + " could not be found"));
        else
            getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Image got from " + location, new Date()));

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
            throw new ResourceNotFound("CFile could not be found ", new Throwable("CFile at " + location + " could not be found"));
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
            throw new ResourceNotFound("config.properties file cannot be found ", new Throwable("CFile could not be found at " + "src/main/java/ClassyCrafT/config.properties"));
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
            throw new ResourceNotFound("config.properties file cannot be found ", new Throwable("CFile could not be found at " + "src/main/java/ClassyCrafT/config.properties"));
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

    public static Dimension getDimensionForPercentage(JComponent parent, double percentage) {
        if (parent == null)
            return null;

        int width = parent.getWidth();
        int height = parent.getHeight();

        return new Dimension((int) Math.ceil(width * percentage), height);
    }
}
