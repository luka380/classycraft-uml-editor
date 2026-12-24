package io.github.luka380.classycraft.view.tree;

import io.github.luka380.classycraft.controller.EditorContext;
import io.github.luka380.classycraft.controller.ProjectController;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.NodeEvent;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.JPopupMenu;
import javax.swing.tree.TreePath;

/** Observes the model and shows it as a tree. */
public class ClassyTreeImplementation implements ClassyTree {

    private final EditorContext context;
    private final ProjectController controller;
    private final Consumer<ClassyNode> open;
    private final Map<ClassyNode, ClassyTreeItem> items = new IdentityHashMap<>();
    private ClassyTreeModel model;
    private ClassyTreeView view;

    /** @param open shows a node on the right side of the window */
    public ClassyTreeImplementation(EditorContext context, ProjectController controller, Consumer<ClassyNode> open) {
        this.context = context;
        this.controller = controller;
        this.open = open;
    }

    @Override
    public ClassyTreeView generateTree(ProjectExplorer projectExplorer) {
        model = new ClassyTreeModel(createNode(projectExplorer), controller::rename);
        view = new ClassyTreeView(model, new ClassyTreeView.Listener() {
            @Override
            public void nodeSelected(ClassyTreeItem item) {
                context.setSelectedNode(item == null ? null : item.getNode());
            }

            @Override
            public void nodeOpened(ClassyTreeItem item) {
                open.accept(item.getNode());
            }
        });
        projectExplorer.addSubscriber(this::update);
        return view;
    }

    public void setMenu(JPopupMenu menu) {
        view.setMenu(menu);
    }

    @Override
    public ClassyTreeItem createNode(ClassyNode node) {
        ClassyTreeItem item = new ClassyTreeItem(node);
        items.put(node, item);
        if (node instanceof ClassyNodeComposite composite) {
            composite.getChildren().forEach(child -> item.add(createNode(child)));
        }
        return item;
    }

    @Override
    public void addChild(ClassyTreeItem parent, ClassyNode child) {
        ClassyNodeComposite owner = (ClassyNodeComposite) parent.getNode();
        ClassyTreeItem item = createNode(child);
        model.insertNodeInto(item, parent, owner.getChildren().indexOf(child));
        if (parent.getChildCount() == 1 || parent.isRoot()) {
            view.expandPath(new TreePath(parent.getPath()));
        }
    }

    private void removeChild(ClassyNode child) {
        ClassyTreeItem item = items.get(child);
        boolean wasSelected = view.getSelectionPath() != null
                && new TreePath(item.getPath()).isDescendant(view.getSelectionPath());
        ClassyTreeItem parent = (ClassyTreeItem) item.getParent();
        model.removeNodeFromParent(item);
        forget(child);
        if (wasSelected) {
            view.setSelectionPath(new TreePath(parent.getPath()));
        }
    }

    private void forget(ClassyNode node) {
        items.remove(node);
        if (node instanceof ClassyNodeComposite composite) {
            composite.getChildren().forEach(this::forget);
        }
    }

    private void update(NodeEvent event) {
        ClassyTreeItem source = items.get(event.source());
        switch (event.type()) {
            case CHILD_ADDED -> addChild(source, event.child());
            case CHILD_REMOVED -> removeChild(event.child());
            case CHANGED -> {
                model.nodeChanged(source);
                refreshConnections(source);
            }
        }
    }

    /** The text of a connection contains the names of its ends. */
    private void refreshConnections(ClassyTreeItem source) {
        if (source.getNode() instanceof Interclass box
                && box.getDiagram() != null) {
            box.getDiagram().getConnectionsOf(List.of(box))
                    .forEach(connection -> model.nodeChanged(items.get(connection)));
        }
    }

    @Override
    public void select(ClassyNode node) {
        ClassyTreeItem item = items.get(node);
        if (item != null) {
            TreePath path = new TreePath(item.getPath());
            view.setSelectionPath(path);
            view.scrollPathToVisible(path);
        }
    }
}
