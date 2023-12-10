package ClassyCrafT.gui.swing.model.Project_Explorer;

import ClassyCrafT.PatternsAndImplementations.Factory.CNodeI;

public class CPackage extends CTreeNodeComposite implements CNodeI {
    public CPackage(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CPackage))
            return false;

        return this.name.equals(((CPackage) obj).name);
    }

    @Override
    public void build() {

    }
}