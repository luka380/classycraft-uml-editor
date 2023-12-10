package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;

public class ProjectExplorer extends CTreeNodeComposite implements CNodeI {
    public ProjectExplorer(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ProjectExplorer;
    }

    @Override
    public void build() {
    }
}