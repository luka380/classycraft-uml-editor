package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Patterns.Subscriber_Publisher.TransferObject;
import ClassyCrafT.Project_Explorer.CProject;
import ClassyCrafT.gui.swing.controller.PackageController;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableListModel;
import ClassyCrafT.gui.swing.model.GenericModels.CObservableModel;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.model.Tab;

import javax.swing.*;

public class ProjectView extends JPanel {


    protected JLabel projectName = new JLabel();
    protected JLabel creatorName = new JLabel();
    protected JTabbedPane tabbedPane = new JTabbedPane();
    public final CObservableListModel<Tab> tabs;
    public final CObservableModel<Pair<String, String>> strings;

    public final PackageController controller;

    public ProjectView(CObservableListModel<Tab> tabs, CObservableModel<Pair<String, String>> strings, CObservableModel<CProject> selectedProject) {
        super();
        this.strings = strings;
        this.tabs = tabs;
        controller = new PackageController();

        BoxLayout ly = new BoxLayout(this, BoxLayout.Y_AXIS);
        this.setLayout(ly);

        this.add(projectName);
        this.add(creatorName);
        this.add(tabbedPane);

        initComponents();
    }

    private void initComponents() {
        tabs.addSubscriber(new CObservableListModel.CListModelSubscriberAdapter<>() {
            @Override
            public void update(TransferObject<Tab> obj) {
                tabbedPane.removeAll();
                obj.getChange().forEach((p) -> tabbedPane.add(p.getLeft(), p.getRight()));
            }
        });

        strings.addSubscriber(new CObservableModel.CModelSubscriberAdapter<>() {
            @Override
            public void objectSet(TransferObject<Pair<String, String>> obj) {
                if(obj.getChange().get(0).getLeft() == null && obj.getChange().get(0).getRight() == null) {
                    projectName.setText(null);
                    creatorName.setText(null);
                    return;
                }
                projectName.setText("Project name : " + obj.getChange().get(0).getLeft());
                creatorName.setText("Project creator : " + obj.getChange().get(0).getRight());
            }
        });

        tabbedPane.addChangeListener(e -> controller.selectedTab = new Tab(tabbedPane.getTitleAt(tabbedPane.getSelectedIndex() == -1 ? 0 : tabbedPane.getSelectedIndex()), (DiagramView) tabbedPane.getSelectedComponent()));
    }
}
