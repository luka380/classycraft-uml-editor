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

        JOptionPane.showMessageDialog(null, " za radnju sa jednim elementom izabrati akciju i kliknuti i drzati ili samo kliknuti \n " +
                "za radnju sa vise elemenata izabrati selection tool selektovati stvari i izabrati sledecu akciju npr. brisanje kliknuti misem jednom i elementi ce se izbrisati \n " +
                "nekad ce se desiti da se akcije same promene npr. ukoliko izmenite klasu tako da prelazi u neku drugu po velicini program sam prelazi u move state\n " +
                "i forsira vas da komponentu premestine na odgovaracuje mesto, pomeranje je moguce ili samo kliko ili prethodno selektovanim elementima");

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
