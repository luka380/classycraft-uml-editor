package ClassyCrafT.core;

import ClassyCrafT.gui.swing.model.Settings;
import ClassyCrafT.Logger.Message;
import ClassyCrafT.Patterns.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.view.MainFrame;

import static ClassyCrafT.gui.swing.controller.Utils.loadSettings;

public class ApplicationFramework implements Subscriber<Message> {

    public static Settings settings;
    private static ApplicationFramework instance;

    private ApplicationFramework(){
        settings = loadSettings();
    }

    public void initialize(){
        MainFrame.getInstance().setVisible(true);
    }

    public static ApplicationFramework getInstance(){
        if(instance==null){
            instance = new ApplicationFramework();
        }
        return instance;
    }

    @Override
    public void update(Message message) {
        //napravi novi prozor sa obavestenjem
    }
}
