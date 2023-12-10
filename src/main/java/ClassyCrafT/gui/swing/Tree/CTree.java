package ClassyCrafT.gui.swing.Tree;

import ClassyCrafT.gui.swing.model.Project_Explorer.ProjectExplorer;

public interface CTree {

    CTreeView generateTree(ProjectExplorer projectExplorer);

    void addChild(CTreeItem parent);

    CTreeItem getSelectedNode();

}