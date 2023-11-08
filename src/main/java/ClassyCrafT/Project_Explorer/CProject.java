package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;

public class CProject extends CJTreeNode implements CJTreeNodeInt {

    public String projectCreator;

    public CProject(String name, String creator, File file) {
        super(name);
        this.projectCreator = creator;
        this.file = file;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CProject))
            return false;

        if(!this.name.equals(((CProject) obj).name))
            return false;

        for (CJTreeNode com: ((CProject) obj).getChildren()) {
            if(!this.getChildren().contains(com))
                return false;
        }

        for (CJTreeNode com: this.getChildren()) {
            if(!((CProject) obj).getChildren().contains(com))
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
