package ClassyCrafT.Project_Explorer;

import javax.swing.tree.TreePath;

public class CTreeImp implements CTree {

    public CTreeModel model;
    public CTreeView view;

    public CTreeImp(CTreeItem item) {
        if(item == null)
            item = new CTreeItem(new ProjectExplorer("Project Explorer"));
        this.model = new CTreeModel(item);
        this.view = new CTreeView(model, null);
    }

    @Override
    public CTreeView generateTree(ProjectExplorer projectExplorer) {
        return this.view;
    }

    @Override
    public void addChild(CTreeItem parent) {
        CTreeNode node = parent.getNode();
        //TODO
    }

    @Override
    public CTreeItem getSelectedNode() {
        TreePath p = view.getSelectionModel().getSelectionPath();
        if(p == null)
            return null;
        return (CTreeItem) p.getLastPathComponent();
    }
}
