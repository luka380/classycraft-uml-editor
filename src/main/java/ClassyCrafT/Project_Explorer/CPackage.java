package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;
import java.util.ArrayList;

public class CPackage extends CJTreeNode implements CJTreeNodeInt {
    public CPackage(String name, File file) {
        super(name);
        this.file = file;
        children = new ArrayList<>();
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CPackage))
            return false;

        if(!this.name.equals(((CPackage) obj).name))
            return false;

        for (CJTreeNode com: ((CPackage) obj).getChildren()) {
            if(!this.getChildren().contains(com))
                return false;
        }

        for (CJTreeNode com: this.getChildren()) {
            if(!((CPackage) obj).getChildren().contains(com))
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