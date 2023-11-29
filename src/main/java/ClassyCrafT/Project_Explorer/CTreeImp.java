package ClassyCrafT.Project_Explorer;

import ClassyCrafT.gui.swing.controller.CTreeController;

import javax.swing.tree.TreePath;

public class CTreeImp implements CTree {

    public CTreeModel model;
    public CTreeView view;

    public CTreeImp() {
    }

    @Override
    public CTreeView generateTree(ProjectExplorer projectExplorer) {
        if (projectExplorer == null)
            projectExplorer = new ProjectExplorer("Project Explorer");

        CTreeItem item = new CTreeItem(projectExplorer);
        this.model = new CTreeModel(item);
        this.view = new CTreeView(model, new CTreeController(model));
        return this.view;
    }

    @Override
    public void addChild(CTreeItem parent) {
    }

    @Override
    public CTreeItem getSelectedNode() {
        TreePath p = view.getSelectionModel().getSelectionPath();
        if (p == null)
            return null;
        return (CTreeItem) p.getLastPathComponent();
    }
}
