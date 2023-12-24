package ClassyCrafT;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.ActionManager;

public class AppCore {
    public static final ActionManager actionManager = new ActionManager();
    public static void main(String[] args) {
        ApplicationFramework appCore = ApplicationFramework.getInstance();
        appCore.initialize();
    }
}