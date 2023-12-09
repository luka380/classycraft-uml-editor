package ClassyCrafT.gui.swing.controller.Listeners;

import ClassyCrafT.gui.swing.model.CTreeModelEvent;

public interface CTreeModelListener {

    void nodeAdded(CTreeModelEvent e);

    void nodeRemoved(CTreeModelEvent e);

    void nodeValueChanged(CTreeModelEvent e);

    void treeStructureChanged(CTreeModelEvent e);
}
