package ClassyCrafT.core;

import ClassyCrafT.PatternsAndImplementations.Logger.Message;
import ClassyCrafT.PatternsAndImplementations.Subscriber_Publisher.Subscriber;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CNodeModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.model.Settings;
import ClassyCrafT.gui.swing.view.MainFrame;
import ClassyCrafT.gui.swing.view.WorkingAreaView;

import javax.swing.*;

import static ClassyCrafT.gui.swing.controller.Utils.loadSettings;

public class ApplicationFramework implements Subscriber<Message> {

    public static Settings settings;
    public static WorkingAreaView workingAreaView;
    public static CObModel<CNodeModel> treeModel;
    public static CObModel<CTreeNode> selectedItem;
    public static CObModel<CTreeNodeComposite> selectedPP;
    private static ApplicationFramework instance;

    private ApplicationFramework() {
        settings = loadSettings();
    }

    public static ApplicationFramework getInstance() {
        if (instance == null) {
            instance = new ApplicationFramework();
        }
        return instance;
    }

    public void initialize() {
        MainFrame.getInstance().setVisible(true);
    }

    @Override
    public void update(Message message) {
        if (message.type == Message.Type.WARNING)
            if (message.message != null)
                JOptionPane.showMessageDialog(null, message.message);
    }
}
