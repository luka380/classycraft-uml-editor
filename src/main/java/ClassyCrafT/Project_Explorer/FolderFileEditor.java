package ClassyCrafT.Project_Explorer;

import ClassyCrafT.Logger.Message;
import ClassyCrafT.core.ApplicationFramework;
import ClassyCrafT.gui.swing.controller.Utils;
import ClassyCrafT.gui.swing.model.Settings;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class FolderFileEditor {

    private final List<Project> openProjects = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    public List<ActionListener> listeners = new ArrayList<>();
    private Settings settings = ApplicationFramework.settings;
    private CustomJTreeNode root;
    private final String extension = ".zip";
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public CustomJTreeNode getRoot() {
        return root;
    }

    public FolderFileEditor() {
    }

    public void createZip(Project project) {
        String path = project.parent.getLocation() + "/" + project.name + extension;
        project.file = new File(path);
        //check for the file with the same name

        try (FileOutputStream fos = new FileOutputStream(path); ZipOutputStream zipOut = new ZipOutputStream(fos)) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "ProjectFactory created", new Date()));
        } catch (IOException e) {
            Utils.getMessageGenerator().publish(new Message(Message.Type.ERROR, e, new Date()));
        }
    }

    public void createZip(File file) {
        String path = file.getAbsolutePath();

        try (FileOutputStream fos = new FileOutputStream(path + extension); ZipOutputStream zos = new ZipOutputStream(fos)) {
            zipFolder(path, path, zos);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void zipFolder(String folderPath, String sourceFolder, ZipOutputStream zos) throws IOException {
        File folder = new File(folderPath);
        if (!folder.isDirectory())
            return;

        for (String fileName : folder.list()) {
            String filePath = folderPath + File.separator + fileName;
            File test = new File(filePath);

            if (test.isDirectory()) {
                String zipEntryName = filePath.replace(sourceFolder + File.separator, "");
                ZipEntry zipEntry = new ZipEntry(zipEntryName + "/");
                zos.putNextEntry(zipEntry);
                zos.closeEntry();
                zipFolder(filePath, sourceFolder, zos);
                continue;
            }

            FileInputStream fis = new FileInputStream(filePath);
            String zipEntryName = filePath.replace(sourceFolder + File.separator, "");
            ZipEntry zipEntry = new ZipEntry(zipEntryName);
            zos.putNextEntry(zipEntry);
            byte[] bytes = new byte[1024];
            int length;
            while ((length = fis.read(bytes)) >= 0) {
                zos.write(bytes, 0, length);
            }
            fis.close();
        }
    }

    public void openProject(Project project) {
//        if(openProjects.contains(project))
//            return;
//        openProjects.add(project);
        createUnZip(project.file);
    }

    public void closeProject(Project project) {
        openProjects.remove(project);

        String targetPath = project.file.getAbsolutePath();
        deleteFile(project.file);
        File folder = new File(getNameWithoutExtension(targetPath));
        if (folder.exists() && folder.isDirectory()) {
            if (folder.listFiles() != null) {
                createZip(folder);
            } else createZip(folder);
        } else if (folder.listFiles() != null) return;

        deleteFile(folder);
    }

    public boolean deleteFile(File folder) {
        if (folder.isFile()) {
            return folder.delete();
        } else {
            if(folder.isDirectory()) {
                for (File file : folder.listFiles()) {
                    if (!deleteFile(file))
                        return false;
                }
            }
        }
        return folder.delete();
    }

    public void createUnZip(File file) {
        String destDir = getNameWithoutExtension(file.getAbsolutePath());
        File destFolder = new File(destDir);
        if (destFolder.exists()) {
            destFolder.delete();
        }
        destFolder.mkdir();

        unZip(file, destDir);
    }

    private void unZip(File file, String destDir) {
        try (FileInputStream fis = new FileInputStream(file.getAbsolutePath()); ZipInputStream zis = new ZipInputStream(fis)) {
            ZipEntry zipEntry = zis.getNextEntry();
            while (zipEntry != null) {
                String fileName = zipEntry.getName();
                File newFile = new File(destDir + File.separator + fileName);
                File checkFolders = new File(newFile.getAbsolutePath().replace("\\" + newFile.getName(), ""));
                if (!checkFolders.exists()) {
                    checkFolders.mkdirs();
                }

                if (zipEntry.isDirectory()) {
                    newFile.mkdirs();
                    zis.closeEntry();
                    zipEntry = zis.getNextEntry();
                    continue;
                }

                try (FileOutputStream fos = new FileOutputStream(newFile);) {
                    byte[] bytes = new byte[1024];
                    int length;
                    while ((length = zis.read(bytes)) >= 0) {
                        fos.write(bytes, 0, length);
                    }
                }

                zis.closeEntry();
                zipEntry = zis.getNextEntry();
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean createFile(CustomJTreeNode node) {

        File file = new File(node.getLocation());
        boolean check;

        try {
            if (node instanceof CustomFile) {
                file = new File(node.getParent().getLocation() + "/" + node.name + ".txt");
                check = file.createNewFile();
                node.file = file;
                return check;
            } else if (node instanceof CustomFolder) {
                file = new File(node.getParent().getLocation() + "/" + node.name);
                check = file.mkdir();
                node.file = file;
                return check;
            } else if (node instanceof Project) {
                createZip((Project) node);
                node.file = new File(file.getAbsolutePath() + extension);
                return true;
            } else if (node instanceof Package) {

                CustomJTreeNode parent = node.parent;
                if (!(parent instanceof Project) && !(parent instanceof Package))
                    return false;

                while (!(parent instanceof Project))
                    parent = parent.parent;

//                if (!openProjects.contains(parent))
//                    return false;

                file = new File(node.getParent().getLocation() + "/" + node.name);
                check = file.mkdir();
                node.file = file;
                return check;
            } else if (node instanceof Diagram) {
                file = new File(node.getParent().getLocation() + "/" + node.name + ".txt");
                check = file.createNewFile();
                node.file = file;
                return check;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    private void print(CustomJTreeNode node){
        System.out.println(node.name);
        if(node.getChildren() != null || !node.getChildren().isEmpty())
            for (CustomJTreeNode nodes : node.getChildren()) {
                print(nodes);
            }
    }

    public void discover() {
        System.out.println("Discovering");
        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Checking for new files", new Date()));

        File f = new File(settings.projectSaveLocation);

        if (!f.exists()) {
            JFileChooser chooser = new JFileChooser("C:\\");
            chooser.setDialogTitle("Select default ProjectFactory save location");
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.showDialog(null, "Open");
            settings.projectSaveLocation = chooser.getSelectedFile().getAbsolutePath();
            f = new File(settings.projectSaveLocation);
            Utils.saveSettings(settings);
        }

        CustomFolder temproot = new CustomFolder(f.getName());

        openProjects.clear();
        projects.clear();
        getFromFolder(f, temproot);

        if (!temproot.equals(root)) {

            root = temproot;
            listeners.forEach((l) -> l.actionPerformed(new ActionEvent(this, 0, "root changed")));
            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "CustomFile structure changed, creating new structure", new Date()));
        } else
            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "CustomFile structure not changed", new Date()));

        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Checking finished", new Date()));
    }

    private String getExtension(File file) {
        int lastIndexOfDot = file.getName().lastIndexOf(".");
        if (lastIndexOfDot == -1) return "";
        return file.getName().substring(lastIndexOfDot);
    }

    private String getNameWithoutExtension(String path) {
        int lastIndexOfDot = path.lastIndexOf(".");
        return path.substring(0, lastIndexOfDot);
    }

    private boolean isOpened(String folderName){
        for (Project project : projects) {
            String name = getNameWithoutExtension(project.file.getName());
            if(name.equals(folderName))
                return true;
        }
        return false;
    }

    private void getFromFolder(File folder, CustomFolder current) {
        if (folder.listFiles() == null) return;

        for (File fileEntry : folder.listFiles()) {
            if (getExtension(fileEntry).equals(extension)) {
                Project project = new Project(getNameWithoutExtension(fileEntry.getName()), "");
                project.file = fileEntry;
                current.addChild(project);
                projects.add(project);
                openProject(project);
            }
        }

        for (File fileEntry : folder.listFiles()) {
            if (fileEntry.isHidden())
                continue;
            if (fileEntry.isDirectory()) {
                if(isOpened(fileEntry.getName()))
                {
                    Project project = projects.stream().filter((p)->(fileEntry.getAbsolutePath() + extension).equals(p.file.getAbsolutePath())).findFirst().get();
                    openLikeProject(fileEntry, project);
                    continue;
                }
                CustomFolder p = new CustomFolder(fileEntry.getName());
                p.file = fileEntry;
                current.addChild(p);
                getFromFolder(fileEntry, p);
            } else if(!getExtension(fileEntry).equals(extension)){
                current.addChild(new CustomFile(fileEntry.getName(), fileEntry));
            }
        }
    }

    private void openLikeProject(File folder, CustomJTreeNode current) {
        if (folder.listFiles() == null) return;

        for (File fileEntry : folder.listFiles()) {
            if (fileEntry.isHidden())
                continue;
            if (fileEntry.isDirectory()) {
                Package p = new Package(fileEntry.getName());
                p.file = fileEntry;
                current.addChild(p);
                openLikeProject(fileEntry, p);
            }
           else {
                current.addChild(new Diagram(fileEntry.getName(), fileEntry));
            }
        }
    }
}
