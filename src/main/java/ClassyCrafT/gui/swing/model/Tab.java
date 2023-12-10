package ClassyCrafT.gui.swing.model;

import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;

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
