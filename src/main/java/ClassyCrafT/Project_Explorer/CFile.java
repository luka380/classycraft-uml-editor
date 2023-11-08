package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Leaf;
import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;

public class CFile extends CJTreeNode implements Leaf<CJTreeNode>, CJTreeNodeInt {

    public CFile(String name, File file) {
        super(name);
        this.file = file;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CFile))
            return false;

        CFile cFile = (CFile) obj;

        if(!this.name.equals(cFile.name))
            return false;

        if(file != cFile.file)
            return false;
        if(cFile.file == null)
            return false;

        return this.file.equals(((CFile) obj).file);
    }

    @Override
    public boolean getAllowsChildren() {
        return false;
    }

    @Override
    public boolean isLeaf() {
        return true;
    }

    @Override
    public void build() {

    }
}