package ClassyCrafT.Patterns.Factory;

import ClassyCrafT.Project_Explorer.CProject;

import javax.swing.*;

public class ProjectFactory extends AbstractCJTreeNodeFactory {

    @Override
    protected CJTreeNodeInt createCustomJTreeNode() {
        String name = JOptionPane.showInputDialog(null, "Enter project name: ", "Project creation", JOptionPane.PLAIN_MESSAGE);
        if (name == null)
            return null;

        String creator = JOptionPane.showInputDialog(null, "Enter creator name: ", "Project creation", JOptionPane.PLAIN_MESSAGE);
        if (creator == null)
            return null;
        return new CProject(name, creator, null);
    }
}