package ClassyCrafT.gui.swing.model;

import ClassyCrafT.gui.swing.model.GenericModels.Pair;

import javax.swing.*;

public class Tab extends Pair<String, JPanel> {

    public Tab(String tabName, JPanel panel) {
        super(tabName, panel);
    }

    public String getTabName() {
        return getLeft();
    }

    public JPanel getTabPanel() {
        return getRight();
    }
}
