package io.github.luka380.classycraft.view.tree;

import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPopupMenu;
import javax.swing.JTree;
import javax.swing.ToolTipManager;
import javax.swing.tree.TreePath;
import javax.swing.tree.TreeSelectionModel;

/** The Swing tree with the icons, the context menu and the double click. */
public class ClassyTreeView extends JTree {

    private static final int ROW_HEIGHT = 24;

    /** What the tree asks its surroundings to do. */
    public interface Listener {

        void nodeSelected(ClassyTreeItem item);

        void nodeOpened(ClassyTreeItem item);
    }

    ClassyTreeView(ClassyTreeModel model, Listener listener) {
        super(model);
        setName("tree");
        ClassyTreeCellRenderer renderer = new ClassyTreeCellRenderer();
        setCellRenderer(renderer);
        setCellEditor(new ClassyTreeCellEditor(this, renderer));
        setEditable(true);
        setRowHeight(ROW_HEIGHT);
        setToggleClickCount(0);
        getSelectionModel().setSelectionMode(TreeSelectionModel.SINGLE_TREE_SELECTION);
        ToolTipManager.sharedInstance().registerComponent(this);
        addTreeSelectionListener(e -> listener.nodeSelected((ClassyTreeItem) getLastSelectedPathComponent()));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                TreePath path = getPathForLocation(event.getX(), event.getY());
                if (event.getClickCount() == 2 && path != null) {
                    listener.nodeOpened((ClassyTreeItem) path.getLastPathComponent());
                }
            }
        });
    }

    /** A right click also selects the row, so that the menu always belongs to the selected node. */
    void setMenu(JPopupMenu menu) {
        setComponentPopupMenu(menu);
    }

    @Override
    public Point getPopupLocation(MouseEvent event) {
        if (event != null) {
            TreePath path = getPathForLocation(event.getX(), event.getY());
            if (path != null) {
                setSelectionPath(path);
            }
        }
        return super.getPopupLocation(event);
    }
}
