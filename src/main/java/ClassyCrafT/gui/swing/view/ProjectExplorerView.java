package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Project_Explorer.CustomJTree;
import ClassyCrafT.Project_Explorer.CustomJTreeModel;

public class ProjectExplorerView extends CustomJTree {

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
        CustomJTreeModel pa = (CustomJTreeModel) this.getModel();
        pa.setRoot(editor.getRoot());
        this.updateUI();
    }

    private void changeDetected() {
        CustomJTreeModel pa = (CustomJTreeModel) this.getModel();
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
