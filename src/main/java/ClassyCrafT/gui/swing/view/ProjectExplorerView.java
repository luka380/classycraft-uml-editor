package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Project_Explorer.CJTree;
import ClassyCrafT.Project_Explorer.CJTreeModel;

public class ProjectExplorerView extends CJTree {

    private final Thread periodicCheck = new Thread(() -> {
        while (!Thread.interrupted()) {
            try {
                Thread.sleep(20000);
                editor.discover();
            } catch (InterruptedException e) {
                break;
            }
        }
    });

    public ProjectExplorerView() {
        editor.listeners.add((p) -> changeDetected());
        editor.discover();
        CJTreeModel pa = (CJTreeModel) this.getModel();
        pa.setRoot(editor.getRoot());
        this.updateUI();
    }

    private void changeDetected() {
        CJTreeModel pa = (CJTreeModel) this.getModel();
        pa.setRoot(editor.getRoot());
        this.updateUI();
    }

    public void startPeriodicCheck() {
        periodicCheck.start();
    }

    public void endPeriodicCheck() {
        periodicCheck.interrupt();
    }

}
