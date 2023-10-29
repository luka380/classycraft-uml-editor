package ClassyCrafT.core;

import ClassyCrafT.logger.LogPackage;
import ClassyCrafT.subscriber_Publisher.Subscriber;
import ClassyCrafT.swing.view.MainFrame;

public class ApplicationFramework implements Subscriber<LogPackage> {

    private static ApplicationFramework instance;

    //buduca polja za model celog projekta

    private ApplicationFramework(){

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
    public void update(LogPackage message) {
        //napravi novi prozor sa obavestenjem
    }
}
