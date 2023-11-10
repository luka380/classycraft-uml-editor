package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.view.AboutUsView;
import ClassyCrafT.gui.swing.view.MainFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class AboutAction extends AbstractAction {

    public AboutAction() {
        Icon icon = Utils.getAndScale("/images/about.png", 30, 30);

        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, icon);
        putValue(NAME, "About");
        putValue(SHORT_DESCRIPTION, "About");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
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
