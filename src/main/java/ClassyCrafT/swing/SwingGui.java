package ClassyCrafT.swing;

import ClassyCrafT.core.Gui;
import ClassyCrafT.swing.view.MainFrame;

public class SwingGui implements Gui {

    private MainFrame mainFrame;

    @Override
    public void start() {
        mainFrame = MainFrame.getInstance();
        mainFrame.setVisible(true);
    }

}
