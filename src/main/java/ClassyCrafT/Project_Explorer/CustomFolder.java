package ClassyCrafT.Project_Explorer;

import java.util.ArrayList;
import java.util.List;

public class CustomFolder extends CustomJTreeNode {
    public CustomFolder(String name) {
        super(name);
        children = new ArrayList<>();
    }

    @Override
    public boolean equals(Object obj) {
        if(!(obj instanceof CustomFolder))
            return false;

        if(!this.name.equals(((CustomFolder) obj).name))
            return false;

        for (CustomJTreeNode com: ((CustomFolder) obj).getChildren()) {
            if(!this.getChildren().contains(com))
                return false;
        }

        for (CustomJTreeNode com: this.getChildren()) {
            if(!((CustomFolder) obj).getChildren().contains(com))
                return false;
        }
        return true;
    }
}