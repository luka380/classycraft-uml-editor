package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.controller.Serializers.ToJavaClassSerializer;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.view.AboutUsView;
import ClassyCrafT.gui.swing.view.MainFrame;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;

public class AboutAction extends AbstractCAction {

    public AboutAction() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/about.png"));
        putValue(NAME, "About");
        putValue(SHORT_DESCRIPTION, "About");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        ToJavaClassSerializer toJavaClassSerializer = new ToJavaClassSerializer();
        try {
            toJavaClassSerializer.folderitize(ApplicationFramework.selectedItem.getObject(), new File("SavesClassy"));
        } catch (Exception ex) {
            Utils.publishActionImpossible(ex.getMessage());
        }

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
