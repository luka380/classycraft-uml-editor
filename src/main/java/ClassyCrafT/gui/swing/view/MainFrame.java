package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Project_Explorer.CTreeItem;
import ClassyCrafT.Project_Explorer.CTreeModel;
import ClassyCrafT.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;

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

        CObModel<CTreeModel> treeModel = new CObModel<>(new CTreeModel(null));
        CObModel<CTreeItem> selectedItem = new CObModel<>(null);
        CObModel<CTreeNodeComposite> selectedPP = new CObModel<>(null);

        WorkingAreaController workingAreaController = new WorkingAreaController(treeModel, selectedItem, selectedPP);
        WorkingAreaView workingAreaView = new WorkingAreaView(workingAreaController, treeModel, selectedPP);

        ApplicationFramework.workingAreaView = workingAreaView;
        add(workingAreaView, BorderLayout.CENTER);

        ApplicationFramework.selectedItem = selectedItem;
        ApplicationFramework.selectedPP = selectedPP;
        ApplicationFramework.treeModel = treeModel;
    }
}
