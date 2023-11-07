package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Leaf;

import java.io.File;
import java.util.List;

public class Diagram extends CustomJTreeNode implements Leaf<CustomJTreeNode> {

    public File file;
    public Diagram(String name, File file) {
        super(name);
        this.file = file;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof Diagram))
            return false;

        Diagram diagram = (Diagram) obj;

        if(file != diagram.file)
            return false;
        if(diagram.file == null)
            return false;

        return this.file.equals(diagram.file);
    }
}
