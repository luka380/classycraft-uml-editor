package ClassyCrafT.Project_Explorer;

import javax.swing.event.EventListenerList;
import javax.swing.event.TreeModelEvent;
import javax.swing.event.TreeModelListener;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreeModel;
import javax.swing.tree.TreeNode;
import javax.swing.tree.TreePath;
import java.io.File;
import java.util.EventListener;

public class CTreeModel extends DefaultTreeModel {

    public CTreeModel(CTreeItem root) {
        super(root);
    }
}
