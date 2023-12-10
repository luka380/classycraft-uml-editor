package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.Project_Explorer.CPackage;

import javax.swing.*;

public class PackageFactory extends AbstractCNodeFactory {

    @Override
    protected CNodeI createCNode() {
        String name = JOptionPane.showInputDialog(null, "Enter package name: ", "Package creation", JOptionPane.PLAIN_MESSAGE);
        if (name == null)
            return null;
        return new CPackage(name);
    }
}