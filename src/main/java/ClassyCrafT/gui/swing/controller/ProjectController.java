package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.model.GenericModels.CObModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.model.Project_Explorer.CProject;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.model.Tab;

import java.util.ArrayList;
import java.util.List;

public class ProjectController {

    private final CObModel<CTreeNodeComposite> selectedPP;

    public ProjectController(CObModel<CTreeNodeComposite> selectedPP) {
        this.selectedPP = selectedPP;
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
            return "PROJECT creator: " + ((CProject) selectedPP.getObject()).getProjectCreator();
        return null;
    }

    public List<Tab> getTabs() {
        if (selectedPP.getObject() == null)
            return new ArrayList<>();
        List<Tab> tabs = new ArrayList<>();
        for (CTreeNode node : selectedPP.getObject().children) {
            if (node instanceof CDiagram)
                tabs.add(new Tab(node.getName(), (CDiagram) node));
        }
        return tabs;
    }
}
