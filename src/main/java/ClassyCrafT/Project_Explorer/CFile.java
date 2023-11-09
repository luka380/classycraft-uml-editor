package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Leaf;
import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;

public class CFile extends CTreeNode implements CJTreeNodeInt {

    public CFile(String name, File file) {
        super(name);
        this.file = file;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CFile))
            return false;

        return this.name.equals(((CFile)obj).name);
    }

    @Override
    public void build() {

    }
}