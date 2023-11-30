package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.Project_Explorer.CProject;
import ClassyCrafT.Project_Explorer.CTreeNode;
import ClassyCrafT.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Tab;
import ClassyCrafT.gui.swing.view.DiagramView;

import java.util.ArrayList;
import java.util.List;

public class ProjectController {

    private final CObModel<CTreeNodeComposite> selectedPP;
    private final CObModel<DiagramView> selectedTab;

    public ProjectController(CObModel<CTreeNodeComposite> selectedPP, CObModel<DiagramView> selectedTab) {
        this.selectedPP = selectedPP;
        this.selectedTab = selectedTab;
    }

    public String getProjectName() {
        if (selectedPP.getObject() == null)
            return null;
        return "PROJECT/PACKAGE name: " + selectedPP.getObject().getName();
    }

    public String getProjectCreator() {
        if (selectedPP.getObject() == null)
            return null;
        if (selectedPP.getObject() instanceof CProject)
            return "PROJECT creator: " + ((CProject) selectedPP.getObject()).projectCreator;
        return null;
    }

    public List<Tab> getTabs() {
        if (selectedPP.getObject() == null)
            return new ArrayList<>();
        List<Tab> tabs = new ArrayList<>();
        for (CTreeNode node : selectedPP.getObject().children) {
            if (node instanceof CDiagram)
                tabs.add(new Tab(node.getName(), new DiagramView()));
        }
        return tabs;
    }
}
