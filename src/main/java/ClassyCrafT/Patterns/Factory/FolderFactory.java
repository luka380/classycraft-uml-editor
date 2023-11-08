package ClassyCrafT.Patterns.Factory;

import ClassyCrafT.Project_Explorer.CDiagram;
import ClassyCrafT.Project_Explorer.CFile;
import ClassyCrafT.Project_Explorer.CFolder;

import javax.swing.*;

public class FolderFactory extends AbstractCJTreeNodeFactory{
    @Override
    protected CJTreeNodeInt createCustomJTreeNode() {
        String name = JOptionPane.showInputDialog(null, "Enter folder name: ", "Folder creation", JOptionPane.PLAIN_MESSAGE);
        if(name == null)
            return null;
        return new CFolder(name, null);
    }
}
