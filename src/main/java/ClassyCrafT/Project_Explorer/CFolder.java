package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;
import java.util.ArrayList;

public class CFolder extends CTreeNodeComposite implements CJTreeNodeInt {
    public CFolder(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CFolder))
            return false;

        return this.name.equals(((CFolder) obj).name);
    }

    @Override
    public void build() {

    }
}