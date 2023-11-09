package ClassyCrafT.Project_Explorer;

import lombok.Getter;
import lombok.Setter;

import java.io.File;

@Getter
@Setter
public abstract class CTreeNode {

    protected String name;

    protected File file;

    protected CTreeNode parent;

    public CTreeNode(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object obj) {
        return super.equals(obj);//TODO
    }
}