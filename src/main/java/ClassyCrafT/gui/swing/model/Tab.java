package ClassyCrafT.gui.swing.model;

import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.DiagramView;

public class Tab extends Pair<String, CDiagram> {

    public Tab(String tabName, CDiagram panel) {
        super(tabName, panel);
    }

    public String getTabName() {
        return getLeft();
    }

    public CDiagram getTabPanel() {
        return getRight();
    }
}
