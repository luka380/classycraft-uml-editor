package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;

public class CProject extends CTreeNodeComposite implements CJTreeNodeInt {

    public String projectCreator;

    public CProject(String name, String creator) {
        super(name);
        this.projectCreator = creator;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CProject))
            return false;

        return this.name.equals(((CProject) obj).name);
    }

    @Override
    public void build() {

    }
}
