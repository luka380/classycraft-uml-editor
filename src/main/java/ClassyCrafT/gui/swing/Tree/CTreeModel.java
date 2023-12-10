package ClassyCrafT.gui.swing.Tree;

import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;

import javax.swing.tree.DefaultTreeModel;
import java.util.ArrayList;
import java.util.List;

public class CTreeModel extends DefaultTreeModel {

    public CTreeModel(CTreeItem root) {
        super(root);
    }

    public CTreeItem findItemEquivalent(CTreeNode node) {
        return search((CTreeItem) root, node);
    }

    private CTreeItem search(CTreeItem item, CTreeNode node) {
        if (item.getNode().equals(node))
            return item;
        List<CTreeItem> l = new ArrayList<>();
        item.children().asIterator().forEachRemaining((p) -> l.add((CTreeItem) p));

        for (CTreeItem items : l) {
            CTreeItem tempr = search(items, node);
            if (tempr != null)
                return tempr;
        }
        return null;
    }
}
