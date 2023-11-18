package ClassyCrafT.gui.swing.controller;

import javax.swing.*;

public abstract class AbstractCAction extends AbstractAction {

    public Icon loadIcon(String location) {
        return Utils.getAndScale(location, 30, 30);
    }
}
