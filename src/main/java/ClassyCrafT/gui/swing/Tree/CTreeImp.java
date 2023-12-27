package ClassyCrafT.gui.swing.Tree;

import ClassyCrafT.gui.swing.controller.CTreeController;
import ClassyCrafT.gui.swing.controller.Listeners.CTreeModelListener;
import ClassyCrafT.gui.swing.model.CTreeModelEvent;
import ClassyCrafT.gui.swing.model.DiagramElements.Connection;
import ClassyCrafT.gui.swing.model.DiagramElements.InterClass;
import ClassyCrafT.gui.swing.model.Project_Explorer.CNodeModel;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.model.Project_Explorer.ProjectExplorer;

import javax.swing.event.TreeExpansionEvent;
import javax.swing.event.TreeExpansionListener;
import javax.swing.tree.TreePath;

public class CTreeImp implements CTree {

    public CTreeModel model;
    public CTreeView view;
    public CNodeModel nodeModel;

    @Override
    public CTreeView generateTree(ProjectExplorer projectExplorer) {

        CTreeItem item = new CTreeItem(projectExplorer);
        this.model = new CTreeModel(item);
        this.nodeModel = new CNodeModel(projectExplorer);
        this.view = new CTreeView(model, new CTreeController(nodeModel));

        initComp();

        return this.view;
    }

    private void initComp() {
        nodeModel.addListener(new CTreeModelListener() {
            @Override
            public void nodeAdded(CTreeModelEvent e) {
                CTreeItem parent = model.findItemEquivalent(e.affectedParent);
                addChildRecursively(e.affectedNode, parent);
            }

            @Override
            public void nodeRemoved(CTreeModelEvent e) {
                CTreeItem child = model.findItemEquivalent(e.affectedNode);
                model.removeNodeFromParent(child);
            }

            @Override
            public void nodeValueChanged(CTreeModelEvent e) {
                CTreeItem item = model.findItemEquivalent(e.affectedNode);
                item.setName(e.affectedNode.getName());
                model.nodeChanged(item);
            }

            @Override
            public void treeStructureChanged(CTreeModelEvent e) {
            }
        });

        view.addTreeExpansionListener(new TreeExpansionListener() {
            @Override
            public void treeExpanded(TreeExpansionEvent event) {

            }

            @Override
            public void treeCollapsed(TreeExpansionEvent event) {
                CTreeItem item = (CTreeItem) event.getPath().getLastPathComponent();
                view.expandPath(new TreePath(item.getPath()));
            }
        });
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

    private void addChildRecursively(CTreeNode nodeComposite, CTreeItem parent) {
        if (nodeComposite == null)
            return;

        CTreeItem item = new CTreeItem(nodeComposite);//TODO FIX CONNECTION BY ADDING EQUALS AND ASSIGNING IN TREE INTERRCLASS DIAGRAMELEMENTS

        if (nodeComposite instanceof Connection) {
            Connection connection = (Connection) nodeComposite;
            InterClass from = (InterClass) nodeModel.search(o -> o.equals(connection.from) ? o : null);
            InterClass to = (InterClass) nodeModel.search(o -> o.equals(connection.to) ? o : null);
            if (from != null && to != null) {
                connection.to = to;
                connection.from = from;
            }
        }

        model.insertNodeInto(item, parent, parent.getChildCount());
        view.expandPath(new TreePath(parent.getPath()));
        parent = item;

        if (nodeComposite instanceof CTreeNodeComposite) {
            for (CTreeNode child : ((CTreeNodeComposite) nodeComposite).getChildren()) {
                addChildRecursively(child, parent);
            }
        }
    }
}
