package ClassyCrafT.gui.swing.controller.Serializers;

import ClassyCrafT.PatternsAndImplementations.Logger.Message;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.Project_Explorer.*;
import ClassyCrafT.gui.swing.view.DiagramView;
import com.fasterxml.jackson.databind.ObjectMapper;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Date;

import static javax.swing.JOptionPane.YES_NO_OPTION;

public class Serializer {
    private final JFileChooser folderChooser;
    private final JFileChooser fileChooser;
    private final ObjectMapper objectMapper;
    private final String diagramExtension = "classyd";
    private final String projectExtension = "classyp";
    public File defaultSaveFolder;

    public Serializer() {
        objectMapper = new ObjectMapper();

        this.folderChooser = new JFileChooser();
        folderChooser.setMultiSelectionEnabled(false);
        folderChooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        this.fileChooser = new JFileChooser(defaultSaveFolder);
        fileChooser.setMultiSelectionEnabled(false);
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Project/Diagram", "classyp", "classyd"));
    }

    public File getDefaultSaveFolder() {
        if (defaultSaveFolder == null) {
            folderChooser.setCurrentDirectory(null);
            if (folderChooser.showOpenDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
                defaultSaveFolder = folderChooser.getSelectedFile();
            }
        }
        return defaultSaveFolder;
    }

    public void exportDiagram() {
        DiagramView diagram = (DiagramView) ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent();
        if (diagram == null)
            return;

        JPanel panel = diagram.panel;
        BufferedImage image = new BufferedImage(panel.getWidth(), panel.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        panel.printAll(g);

        if (getDefaultSaveFolder() == null)
            return;

        File expFile = new File(getDefaultSaveFolder(), diagram.diagram.getName() + ".png");
        try {
            if (!expFile.createNewFile()) {
                if (!expFile.delete() || !expFile.createNewFile())
                    return;
            }
        } catch (IOException e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Diagram could not be exported" + e.getMessage(), new Date()));
            return;
        }

        try {
            ImageIO.write(image, "png", expFile);
            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Diagram exported successfully at location: " + expFile.getPath(), new Date()));
        } catch (IOException e) {
            Utils.publishActionImpossible();
            return;
        }
        g.dispose();
    }

    public void serializeToJava(CProject projekat) {
        ToJavaClassSerializer toJavaClassSerializer = new ToJavaClassSerializer();
        File file = getDefaultSaveFolder();
        try {
            toJavaClassSerializer.folderitize(projekat, file);
        } catch (Exception ex) {
            Utils.publishActionImpossible(ex.getMessage());
        }
    }

    public void saveProject() {
        saveProject(null);
    }

    public void saveAsProject() {
        fileChooser.setCurrentDirectory(null);
        fileChooser.resetChoosableFileFilters();
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.setFileFilter(new FileNameExtensionFilter("Project", projectExtension));
        if (fileChooser.showSaveDialog(ApplicationFramework.workingAreaView) == JFileChooser.APPROVE_OPTION) {
            saveProject(fileChooser.getSelectedFile());
        }
    }

    public void saveProject(File file) {
        CTreeNode node = ApplicationFramework.selectedItem.getObject();

        if (!(node instanceof CPackage || node instanceof CProject)) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "Project must be selected in order to be saved", new Date()));
            return;
        }

        while (!(node instanceof CProject))
            node = node.getParent();

        if (file == null)
            file = new File(getDefaultSaveFolder(), node.getName() + "." + projectExtension);
        else
            file = new File(file.getParentFile(), file.getName() + "." + projectExtension);

        try {
            saveNode(file, node);
        } catch (IOException e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Project could not be saved", new Date()));
        }
    }

    public void saveDiagram() {
        DiagramView dijagram = (DiagramView) ApplicationFramework.workingAreaView.getProjectView().getTabbedPane().getSelectedComponent();
        if (dijagram == null || !dijagram.changed)
            return;

        File folder = new File("./src/main/resources/DiagramBlueprints");
        if (!folder.exists() && !folder.mkdirs()) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Could not make diagram folder", new Date()));
            return;
        }

        File file = new File(folder, dijagram.diagram.getName() + "." + diagramExtension);

        try {
            if (!saveNode(file, dijagram.diagram))
                Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Diagram could not be saved", new Date()));
        } catch (IOException e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Diagram could not be saved" + e.getMessage(), new Date()));
        }
    }

    public void openProject() {
        try {
            CTreeNodeComposite project = openNode(CProject.class, null, "Project", projectExtension);
            if (project != null)
                ApplicationFramework.treeModel.getObject().insertNodeInto(project, (CTreeNodeComposite) ApplicationFramework.treeModel.getObject().getRoot());
        } catch (IOException e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Project could not be opened" + e.getMessage(), new Date()));
        }
    }

    public void openDiagram() {
        try {
            CTreeNode cPackage = ApplicationFramework.selectedItem.getObject();
            if (!(cPackage instanceof CPackage)) {
                Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "A package must be selected in order for diagram to be added", new Date()));
                return;
            }
            File folder = new File("./src/main/resources/DiagramBlueprints");

            CTreeNode project = openNode(CDiagram.class, folder, "Diagram", diagramExtension);
            if (project != null)
                ApplicationFramework.treeModel.getObject().insertNodeInto(project, (CTreeNodeComposite) cPackage);
        } catch (IOException e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "Diagram could not be opened" + e.getMessage(), new Date()));
        }
    }

    private boolean saveNode(File file, CTreeNode node) throws IOException {
        if (file == null || file.isDirectory()) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.WARNING, "A correct folder destination must be selected", new Date()));
            return false;
        }

        if (!file.createNewFile()) {
            int opt = JOptionPane.showConfirmDialog(ApplicationFramework.workingAreaView, "File already exists do you want to replace the original file?", "What to do with file?", YES_NO_OPTION);
            if (opt != JOptionPane.OK_OPTION)
                return false;
            if (!file.delete() || !file.createNewFile()) {
                Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, "File could not be created", new Date()));
                return false;
            }
        }

        try (FileWriter fileWriter = new FileWriter(file); PrintWriter printWriter = new PrintWriter(fileWriter)) {
            String json = objectMapper.writeValueAsString(node);
            printWriter.print(json);
            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "File created", new Date()));
        }
        return true;
    }

    private <T extends CTreeNodeComposite> CTreeNodeComposite openNode(Class<T> classtype, File currDirectory, String extensionDescription, String extension) throws IOException {
        fileChooser.resetChoosableFileFilters();
        fileChooser.setAcceptAllFileFilterUsed(false);
        fileChooser.setCurrentDirectory(currDirectory);
        fileChooser.setFileFilter(new FileNameExtensionFilter(extensionDescription, extension));
        if (fileChooser.showOpenDialog(ApplicationFramework.workingAreaView) != JFileChooser.APPROVE_OPTION) {
            return null;
        }

        File file = fileChooser.getSelectedFile();
        CTreeNodeComposite treeNodeComposite = objectMapper.readValue(file, classtype);
        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Node successfully deserialized", new Date()));
        return treeNodeComposite;
    }
}
