package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Factory.CJTreeNodeInt;

import java.io.File;
import java.util.ArrayList;

public class CPackage extends CTreeNodeComposite implements CJTreeNodeInt {
    public CPackage(String name) {
        super(name);
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CPackage))
            return false;

        return this.name.equals(((CPackage) obj).name);
    }

    @Override
    public void build() {

    }
}