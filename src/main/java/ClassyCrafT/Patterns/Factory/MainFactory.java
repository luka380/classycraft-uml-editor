package ClassyCrafT.Patterns.Factory;

import ClassyCrafT.Project_Explorer.CJTreeNode;

public class MainFactory {

    public enum Type{
        PACKAGE,
        DIAGRAM,
        PROJECT,
        FOLDER,
        FILE
    }

    public AbstractCJTreeNodeFactory getFactory(Type type){
        switch (type){
            case PACKAGE:
                return new PackageFactory();
            case DIAGRAM:
                return new DiagramFactory();
            case PROJECT:
                return new ProjectFactory();
            case FOLDER:
                return new FolderFactory();
            case FILE:
                return new FileFactory();
        }
        return null;
    }
}
