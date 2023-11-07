package ClassyCrafT.Project_Explorer;

import java.io.File;

public class Project extends CustomJTreeNode{

    public String projectCreator;
    public File unzipped;

    public Project(String name, String creator) {
        super(name);
        this.projectCreator = creator;
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof Project))
            return false;

        if(!this.name.equals(((Project) obj).name))
            return false;

        for (CustomJTreeNode com: ((Project) obj).getChildren()) {
            if(!this.getChildren().contains(com))
                return false;
        }

        for (CustomJTreeNode com: this.getChildren()) {
            if(!((Project) obj).getChildren().contains(com))
                return false;
        }

        return true;
    }
}
