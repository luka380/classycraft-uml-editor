package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Project_Explorer.CTreeModel;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableListModel;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableModel;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private static MainFrame instance;

    private MainFrame() {
    }

    public static MainFrame getInstance() {
        if (instance == null) {
            instance = new MainFrame();
            instance.initialize();
        }
        return instance;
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

        CObservableListModel<Tab> model1 = new CObservableListModel<>();
        CObservableModel<CTreeModel> model2 = new CObservableModel<>(new CTreeModel(null));
        WorkingAreaView workingAreaView = new WorkingAreaView(model1, model2);

        ApplicationFramework.workingAreaView = workingAreaView;
        add(workingAreaView, BorderLayout.WEST);
    }
}
