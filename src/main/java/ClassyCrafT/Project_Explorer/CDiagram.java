package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Leaf;
import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;

public class CDiagram extends CTreeNode implements CJTreeNodeInt {
    public CDiagram(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CDiagram))
            return false;

        return this.name.equals(((CDiagram) obj).name);
    }

    @Override
    public void build() {

    }
}
