package ClassyCrafT.PatternsAndImplementations.Factory;

import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;

import javax.swing.*;

public class ConnectionFactory extends AbstractCNodeFactory {
    @Override
    protected CNodeI createCNode() {
        String name = JOptionPane.showInputDialog(null, "Enter diagram name: ", "Diagram creation", JOptionPane.PLAIN_MESSAGE);
        if (name == null)
            return null;
        return new CDiagram(name);//TODO CONNECTION FACTORY
    }

    private JPanel getView() {
        return new JPanel();
    }
}
