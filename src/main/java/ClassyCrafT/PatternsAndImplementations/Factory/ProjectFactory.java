package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.Project_Explorer.CProject;

import javax.swing.*;

public class ProjectFactory extends AbstractCNodeFactory {

    @Override
    protected CNodeI createCNode() {
        String name = JOptionPane.showInputDialog(null, "Enter project name: ", "Project creation", JOptionPane.PLAIN_MESSAGE);
        if (name == null)
            return null;

        String creator = JOptionPane.showInputDialog(null, "Enter creator name: ", "Project creation", JOptionPane.PLAIN_MESSAGE);
        if (creator == null)
            return null;
        return new CProject(name, creator);
    }
}