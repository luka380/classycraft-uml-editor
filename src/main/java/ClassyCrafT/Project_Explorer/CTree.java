package ClassyCrafT.Project_Explorer;

public interface CTree {

    CTreeView generateTree(ProjectExplorer projectExplorer);

    void addChild(CTreeItem parent);

    CTreeItem getSelectedNode();

}