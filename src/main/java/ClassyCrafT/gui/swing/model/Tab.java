package ClassyCrafT.gui.swing.model;

import ClassyCrafT.gui.swing.model.GenericModels.Pair;
import ClassyCrafT.gui.swing.view.DiagramView;

import javax.swing.*;

public class Tab extends Pair<String, DiagramView> {

    public Tab(String tabName, DiagramView panel) {
        super(tabName, panel);
    }

    public String getTabName() {
        return getLeft();
    }

    public JPanel getTabPanel() {
        return getRight();
    }
}
