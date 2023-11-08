package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Leaf;
import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;

public class CDiagram extends CJTreeNode implements Leaf<CJTreeNode>, CJTreeNodeInt {
    public CDiagram(String name, File file) {
        super(name);
        this.file = file;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CDiagram))
            return false;

        CDiagram CDiagram = (CDiagram) obj;

        if(file != CDiagram.file)
            return false;
        if(CDiagram.file == null)
            return false;

        return this.file.equals(CDiagram.file);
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
