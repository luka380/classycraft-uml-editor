package ClassyCrafT.gui.swing.view;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.CTreeViewController;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.CListModel;
import ClassyCrafT.gui.swing.model.Pair;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private static MainFrame instance;

    private MainFrame() {
    }

    private void initialize() {
        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        int screenHeight = screenSize.height;
        int screenWidth = screenSize.width;
        setSize(screenWidth / 2, screenHeight / 2);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("ClassyCrafT");

        MyMenyBar menu = new MyMenyBar();
        setJMenuBar(menu);

        MyToolBar toolBar = new MyToolBar();
        add(toolBar, BorderLayout.NORTH);

        CListModel<Pair<String, JPanel>> model1 = new CListModel<>();
        WorkingAreaView workingAreaView = new WorkingAreaView(model1);
        ApplicationFramework.workingAreaView = workingAreaView;

        add(workingAreaView, BorderLayout.WEST);
    }

    public static MainFrame getInstance() {
        if (instance == null) {
            instance = new MainFrame();
            instance.initialize();
        }
        return instance;
    }
}
