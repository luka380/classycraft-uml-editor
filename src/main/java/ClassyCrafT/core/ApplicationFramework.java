package ClassyCrafT.core;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.model.Settings;
import ClassyCrafT.gui.swing.view.MainFrame;
import ClassyCrafT.gui.swing.view.WorkingAreaView;

import javax.swing.*;

import static ClassyCrafT.gui.swing.controller.Utils.loadSettings;

public class ApplicationFramework implements Subscriber<Message> {

    public static Settings settings;
    public static WorkingAreaView workingAreaView;
    private static ApplicationFramework instance;

    private ApplicationFramework() {
        settings = loadSettings();
    }

    public static ApplicationFramework getInstance() {
        if (instance == null) {
            instance = new ApplicationFramework();
        }
        return instance;
    }

    public void initialize() {
        MainFrame.getInstance().setVisible(true);
    }

    @Override
    public void update(Message message) {
        if (message.type == Message.Type.WARNING)
            if (message.message != null)
                JOptionPane.showMessageDialog(null, message.message);
    }
}
