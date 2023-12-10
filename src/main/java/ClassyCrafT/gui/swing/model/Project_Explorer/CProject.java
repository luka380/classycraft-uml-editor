package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;
import ClassyCrafT.gui.swing.model.CTreeNodeEvent;

public class CProject extends CTreeNodeComposite implements CNodeI {

    protected String projectCreator;

    public CProject(String name, String creator) {
        super(name);
        this.projectCreator = creator;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CProject))
            return false;

        return this.name.equals(((CProject) obj).name);
    }

    public String getProjectCreator() {
        return projectCreator;
    }

    public void setProjectCreator(String newName) {
        this.projectCreator = newName;
        updateAll(new CTreeNodeEvent(CTreeNodeEvent.ChangeType.NodeValueChanged, newName));
    }

    @Override
    public void build() {

    }
}
