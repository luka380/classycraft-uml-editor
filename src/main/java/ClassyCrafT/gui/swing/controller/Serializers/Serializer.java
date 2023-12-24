package ClassyCrafT.gui.swing.controller.Serializers;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.Project_Explorer.CProject;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.view.DiagramView;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Serializer {
    private final JFileChooser fileChooser;
    public File defaultSaveFolder;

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

        while (defaultSaveFolder == null) {
            fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

            if (fileChooser.showOpenDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
                defaultSaveFolder = fileChooser.getSelectedFile();
            }
        }
    }

    public void saveProject() {
        saveProject(defaultSaveFolder);
    }

    public void saveProject(File file) {
        CTreeNode node = ApplicationFramework.selectedPP.getObject();

        if (node == null)
            return;

        while (!(node instanceof CProject))
            node = node.getParent();

        saveNode(file, node);
    }

    private void saveNode(File file, CTreeNode node) {
        try (FileWriter fileWriter = new FileWriter(file); PrintWriter printWriter = new PrintWriter(fileWriter)) {
            ObjectMapper objectMapper = new ObjectMapper();
            //TODO Make a new txt file that will be written to
            objectMapper.writeValue(printWriter, node);
        } catch (IOException e) {
            Utils.publishActionImpossible();
        }
    }

    public void exportDiagram() {
        if (fileChooser.showSaveDialog(ApplicationFramework.workingAreaView) != JFileChooser.APPROVE_OPTION)
            return;

        File file = fileChooser.getSelectedFile();

        DiagramView diagram = (DiagramView) ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent();
        if (diagram == null)
            return;

        JPanel panel = diagram.panel;
        //TODO DETERMINE REAL PANEL SIZE (INCLUDING BELOW 0 COORDINATES)
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.printAll(g);

        try {
            ImageIO.write(image, "png", file);
        } catch (IOException e) {
            Utils.publishActionImpossible();
        }
    }

    public void saveAsProject() {
        fileChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (fileChooser.showSaveDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
            defaultSaveFolder = fileChooser.getSelectedFile();
            saveProject(defaultSaveFolder);
        }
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
        saveNode(null, null);
    }
}
