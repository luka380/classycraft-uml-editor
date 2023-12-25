package ClassyCrafT.gui.swing.controller.Serializers;

import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.model.Project_Explorer.CProject;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;
import ClassyCrafT.gui.swing.view.DiagramView;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class Serializer {
    private final JFileChooser folderChooser;
    private final JFileChooser fileChooser;
    public File defaultSaveFolder;

    public Serializer() {
        this.folderChooser = new JFileChooser();
        folderChooser.setMultiSelectionEnabled(false);
        folderChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        while (defaultSaveFolder == null) {
            folderChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

            if (folderChooser.showOpenDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
                defaultSaveFolder = folderChooser.getSelectedFile();
            }
        }

        this.fileChooser = new JFileChooser(defaultSaveFolder);
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Project/Diagram", "classyp", "classyn"));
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
        File nodeDestination = new File(file, node.getName() + ".classyp");
        try {
            nodeDestination.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        try (FileWriter fileWriter = new FileWriter(nodeDestination); PrintWriter printWriter = new PrintWriter(fileWriter)) {
            ObjectMapper objectMapper = new ObjectMapper();
            String json = objectMapper.writeValueAsString(node);
            System.out.println(json);
            printWriter.print(json);
        } catch (IOException e) {
            Utils.publishActionImpossible();
        }
    }

    public void exportDiagram() {
        DiagramView diagram = (DiagramView) ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent();
        if (diagram == null)
            return;

        JPanel panel = diagram.panel;
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.printAll(g);

        File expFile = new File(defaultSaveFolder, "image.png");
        try {
            expFile.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            ImageIO.write(image, "png", expFile);
        } catch (IOException e) {
            Utils.publishActionImpossible();
        }
    }

    public void saveAsProject() {
        if (folderChooser.showSaveDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
            defaultSaveFolder = folderChooser.getSelectedFile();
            saveProject(defaultSaveFolder);
        }
    }


    public void openProject() {
        if (fileChooser.showOpenDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            ObjectMapper obm = new ObjectMapper();
            SimpleModule module = new SimpleModule();
            module.addDeserializer(Color.class, new PaintDeserializer());
            obm.registerModule(module);
            try {
                CTreeNodeComposite node = obm.readValue(file, CProject.class);
                ApplicationFramework.treeModel.getObject().insertNodeInto(node, (CTreeNodeComposite) ApplicationFramework.treeModel.getObject().getRoot());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public void openDiagram() {
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter(".classyd", "classyd"));
        fileChooser.setFileFilter(new FileNameExtensionFilter(".classyd", "classyd"));

        CProject projekat = (CProject) ApplicationFramework.selectedPP.getObject();
        if (fileChooser.showOpenDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION){
            File file = fileChooser.getSelectedFile();
            ObjectMapper obm = new ObjectMapper();
            SimpleModule module = new SimpleModule();
            module.addDeserializer(Color.class, new PaintDeserializer());
            obm.registerModule(module);
            try{
                CTreeNodeComposite node = obm.readValue(file, CDiagram.class);
                ApplicationFramework.treeModel.getObject().insertNodeInto(node, projekat);
            }catch(IOException e){
                throw new RuntimeException(e);
            }

        }

    }

    public void saveDiagram() {
        DiagramView dijagram = (DiagramView) ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent();
        CDiagram di = dijagram.diagram;

        saveNode(null, di);
    }
}
