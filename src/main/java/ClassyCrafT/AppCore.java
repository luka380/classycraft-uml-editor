package ClassyCrafT;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.controller.Serializers.Serializer;

public class AppCore {
    public static final ActionManager actionManager = new ActionManager();
    public static Serializer serializer = new Serializer();

    public static void main(String[] args) {
        ApplicationFramework appCore = ApplicationFramework.getInstance();
        appCore.initialize();
    }
}