package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Patterns.Composite.Leaf;

import java.io.File;

public class CustomFile extends CustomJTreeNode implements Leaf<CustomJTreeNode> {

    public File file;

    public CustomFile(String name, File file) {
        super(name);
        this.file = file;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof CustomFile))
            return false;

        CustomFile customFile = (CustomFile) obj;

        if(!this.name.equals(customFile.name))
            return false;

        if(file != customFile.file)
            return false;
        if(customFile.file == null)
            return false;

        return this.file.equals(((CustomFile) obj).file);
    }
}