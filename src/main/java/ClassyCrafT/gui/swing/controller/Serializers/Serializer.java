package ClassyCrafT.gui.swing.controller.Serializers;

import ClassyCrafT.core.ApplicationFramework;

import javax.swing.*;
import javax.swing.filechooser.FileFilter;
import java.io.File;

public class Serializer {
    private final JFileChooser fileChooser;

    public Serializer() {
        this.fileChooser = new JFileChooser();
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setFileFilter(new FileFilter() {
            @Override
            public boolean accept(File f) {
                return f.isFile() && f.getName().endsWith(".classyp");
            }

            @Override
            public String getDescription() {
                return ".classyp";
            }
        });
    }

    public void saveProject() {
        //TODO SAVE TO PRE DETERMINED LOCATION
    }

    public void exportProject() {
        //TODO SAVE TO PRE DETERMINED LOCATION
    }

    public void saveAsProject() {
        if (fileChooser.showSaveDialog(ApplicationFramework.workingAreaView) != JFileChooser.APPROVE_OPTION)
            return;

        File file = fileChooser.getSelectedFile();
    }

    public void openProject() {
        fileChooser.showOpenDialog(ApplicationFramework.workingAreaView);
        File file = fileChooser.getSelectedFile();
    }

    public void openDiagram() {
        fileChooser.showOpenDialog(ApplicationFramework.workingAreaView);
        File file = fileChooser.getSelectedFile();
    }

    public void saveDiagram() {

    }
}
