package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;

public class CDiagram extends CTreeNodeComposite implements CNodeI {

    public CDiagram(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CDiagram))
            return false;

        if (!this.children.equals(((CDiagram) obj).children))
            return false;

        return this.name.equals(((CDiagram) obj).name);
    }

    @Override
    public void build() {

    }
}
