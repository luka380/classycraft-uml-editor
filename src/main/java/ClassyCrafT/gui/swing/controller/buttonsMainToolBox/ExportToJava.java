package ClassyCrafT.gui.swing.controller.buttonsMainToolBox;

import ClassyCrafT.AppCore;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.AbstractCAction;
import ClassyCrafT.gui.swing.controller.Serializers.ToJavaClassSerializer;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.Project_Explorer.CProject;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.io.File;

public class ExportToJava extends AbstractCAction {

    public ExportToJava() {
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        putValue(SMALL_ICON, loadIcon("/images/java.png"));
        putValue(NAME, "Export project as Java project");
        putValue(SHORT_DESCRIPTION, "Export project as Java project");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        CTreeNode node = ApplicationFramework.selectedItem.getObject();

        if (!(node instanceof CProject)){
            Utils.publishActionImpossible("Project must be selected");
            return;
        }
        AppCore.serializer.serializeToJava((CProject) node);
    }
}
