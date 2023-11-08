package ClassyCrafT.Patterns.Factory;


import ClassyCrafT.Project_Explorer.CDiagram;

import javax.swing.*;
import java.awt.*;

public class DiagramFactory extends AbstractCJTreeNodeFactory {

    @Override
    protected CJTreeNodeInt createCustomJTreeNode() {
        String name = JOptionPane.showInputDialog(null, "Enter diagram name: ", "Diagram creation", JOptionPane.PLAIN_MESSAGE);
        if(name == null)
            return null;
        return new CDiagram(name, null);
    }
}
