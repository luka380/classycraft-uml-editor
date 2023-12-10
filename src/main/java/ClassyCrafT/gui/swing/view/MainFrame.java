package ClassyCrafT.gui.swing.view;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.WorkingAreaController;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CNodeModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private static MainFrame instance;

    private MainFrame() {
        super();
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

        CObModel<CNodeModel> treeModel = new CObModel<>(null);
        CObModel<CTreeNode> selectedItem = new CObModel<>(null);
        CObModel<CTreeNodeComposite> selectedPP = new CObModel<>(null);
        ApplicationFramework.selectedItem = selectedItem;
        ApplicationFramework.selectedPP = selectedPP;
        ApplicationFramework.treeModel = treeModel;

        WorkingAreaController workingAreaController = new WorkingAreaController(treeModel, selectedItem, selectedPP);
        WorkingAreaView workingAreaView = new WorkingAreaView(workingAreaController, treeModel, selectedPP);
        ApplicationFramework.workingAreaView = workingAreaView;

        add(workingAreaView, BorderLayout.CENTER);

    }
}
