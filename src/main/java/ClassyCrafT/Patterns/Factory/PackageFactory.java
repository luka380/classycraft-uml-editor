package ClassyCrafT.Patterns.Factory;

import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.Project_Explorer.CPackage;

import javax.swing.*;

public class PackageFactory extends AbstractCJTreeNodeFactory {

    @Override
    protected CJTreeNodeInt createCustomJTreeNode() {
        String name = JOptionPane.showInputDialog(null, "Enter package name: ", "Package creation", JOptionPane.PLAIN_MESSAGE);
        if(name == null)
            return null;
        return new CPackage(name, null);
    }
}