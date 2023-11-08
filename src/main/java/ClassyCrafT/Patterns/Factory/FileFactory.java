package ClassyCrafT.Patterns.Factory;

import ClassyCrafT.Project_Explorer.CFile;

import javax.swing.*;

public class FileFactory extends AbstractCJTreeNodeFactory {
    @Override
    protected CJTreeNodeInt createCustomJTreeNode() {
        String name = JOptionPane.showInputDialog(null, "Enter file name: ", "File creation", JOptionPane.PLAIN_MESSAGE);
        if (name == null)
            return null;
        return new CFile(name, null);
    }
}
