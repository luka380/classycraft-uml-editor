package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.Project_Explorer.*;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.model.Pair;

import javax.swing.*;
import javax.swing.tree.DefaultTreeModel;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class WorkingAreaController {

    public MouseEvent mouseEvent = null;
    private Consumer<CTreeModel> treeCons;
    private Consumer<List<Pair<String, JPanel>>> tabCons;

//    protected FolderFileEditor editor;

//    public WorkingAreaController(FolderFileEditor editor) {
//        this.editor = editor;
//    }

    public WorkingAreaController() {

    }

    public void updateTree(Consumer<CTreeModel> notify) {
        treeCons = notify;
    }

    public void updateTab(Consumer<List<Pair<String, JPanel>>> notify) {
        tabCons = notify;
    }

    public void branch2Tapped(MouseEvent e){
        mouseEvent = e;
        List<Pair<String, JPanel>> list = new ArrayList<>();
        CTreeItem item = (CTreeItem)e.getSource();

        try {
            int index = ApplicationFramework.workingAreaView.getcTreeImp().model.getIndexOfChild(item.getParent(), item);
            if(index == -1)
            {
                tabCons.accept(new ArrayList<>());
                return;
            }
        } catch (Exception exception){
            //to do later update
        }

        if(item == null)
            return;
        CTreeNode node = item.getNode();
        if(node == null)
            return;
        if(node instanceof CTreeNodeComposite) {
            for (CTreeNode nodes : ((CTreeNodeComposite) node).getChildren()) {
                if(nodes instanceof CDiagram)
                    list.add(new Pair<>(nodes.getName(), new JPanel()));
            }
            tabCons.accept(list);
        }
    }
}
