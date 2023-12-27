package ClassyCrafT.gui.swing.view;

import ClassyCrafT.AppCore;
import ClassyCrafT.gui.swing.controller.ActionManager;
import ClassyCrafT.gui.swing.controller.buttonsMainToolBox.ExportDiagramAction;

import javax.swing.*;

public class MyToolBar extends JToolBar {
    public MyToolBar() {
        super(HORIZONTAL);
        setFloatable(false);

        ActionManager actionManager = AppCore.actionManager;
        add(actionManager.getAction(ActionManager.ActionType.ExitAction));
        add(actionManager.getAction(ActionManager.ActionType.AboutAction));
        add(actionManager.getAction(ActionManager.ActionType.AddComponentAction));
        add(actionManager.getAction(ActionManager.ActionType.RemoveComponentAction));
        add(actionManager.getAction(ActionManager.ActionType.EditAction));
        add(actionManager.getAction(ActionManager.ActionType.EditCreatorAction));
        add(actionManager.getAction(ActionManager.ActionType.UndoAction));
        add(actionManager.getAction(ActionManager.ActionType.RedoAction));
        add(actionManager.getAction(ActionManager.ActionType.SaveAction));
        add(actionManager.getAction(ActionManager.ActionType.SaveAsAction));
        add(actionManager.getAction(ActionManager.ActionType.OpenAction));
        add(actionManager.getAction(ActionManager.ActionType.ExportDiagramAction));
        add(actionManager.getAction(ActionManager.ActionType.OpenDiagram));
        add(actionManager.getAction(ActionManager.ActionType.SaveDiagram));
    }
}