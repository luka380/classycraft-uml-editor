package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

public class ProjectExplorer extends CTreeNodeComposite implements CJTreeNodeInt {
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