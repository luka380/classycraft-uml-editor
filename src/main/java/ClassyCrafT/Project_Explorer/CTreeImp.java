package ClassyCrafT.Project_Explorer;

public class CTreeImp implements CTree {

    public CTreeModel model;
    public CTreeView view;

    public CTreeImp(CTreeItem item) {
        if(item == null)
            item = new CTreeItem(new ProjectExplorer("Project Explorer"));
        this.model = new CTreeModel(item);
        this.view = new CTreeView(model);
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
        return (CTreeItem) view.getSelectionModel().getSelectionPath().getLastPathComponent();
    }
}
