package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.view.AboutUsView;
import ClassyCrafT.gui.swing.view.MainFrame;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AboutUs {

    public AboutUs() {
        AboutUsView view = new AboutUsView();
        view.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                MainFrame.getInstance().setEnabled(false);
            }

            @Override
            public void windowClosing(WindowEvent e) {
                MainFrame.getInstance().setEnabled(true);
            }
        });
        view.start();
    }
}
