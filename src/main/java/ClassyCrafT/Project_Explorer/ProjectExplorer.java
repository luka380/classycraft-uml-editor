package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

public class ProjectExplorer extends CTreeNodeComposite implements CJTreeNodeInt {
    public ProjectExplorer(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CPackage))
            return false;

        return this.name.equals(((CPackage) obj).name);
    }

    @Override
    public void build() {

    }
}