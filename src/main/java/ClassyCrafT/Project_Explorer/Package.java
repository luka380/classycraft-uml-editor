package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Composite;

import java.util.ArrayList;
import java.util.List;

public class Package extends CustomJTreeNode{
    public Package(String name) {
        super(name);
        children = new ArrayList<>();
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof Package))
            return false;

        if(!this.name.equals(((Package) obj).name))
            return false;

        for (CustomJTreeNode com: ((Package) obj).getChildren()) {
            if(!this.getChildren().contains(com))
                return false;
        }

        for (CustomJTreeNode com: this.getChildren()) {
            if(!((Package) obj).getChildren().contains(com))
                return false;
        }

        return true;
    }
}