package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;
import java.util.ArrayList;

public class CFolder extends CJTreeNode implements CJTreeNodeInt {
    public CFolder(String name, File file) {
        super(name);
        this.file = file;
        children = new ArrayList<>();

    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CFolder))
            return false;

        if(!this.name.equals(((CFolder) obj).name))
            return false;

        for (CJTreeNode com: ((CFolder) obj).getChildren()) {
            if(!this.getChildren().contains(com))
                return false;
        }

        for (CJTreeNode com: this.getChildren()) {
            if(!((CFolder) obj).getChildren().contains(com))
                return false;
        }
        return true;
    }

    @Override
    public boolean getAllowsChildren() {
        return true;
    }

    @Override
    public boolean isLeaf() {
        return false;
    }

    @Override
    public void build() {

    }
}