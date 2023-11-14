//package ClassyCrafT.gui.swing.controller;
//
//import ClassyCrafT.Logger.Message;
//import ClassyCrafT.Project_Explorer.*;
//import ClassyCrafT.core.ApplicationFramework;
//import ClassyCrafT.gui.swing.model.Settings;
//
//import javax.swing.*;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.io.File;
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//import java.util.concurrent.locks.ReentrantReadWriteLock;
//
//@Deprecated
//public class FolderFileEditor {
//
//    private final FileZipper zipper = new FileZipper();
//    private final List<CProject> openCProjects = new ArrayList<>();
//    private final List<CProject> CProjects = new ArrayList<>();
//    public List<ActionListener> listeners = new ArrayList<>();
//    private Settings settings = ApplicationFramework.settings;
//    private CTreeNode root;
//    private final String extension = ".zip";
//    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
//
//    public CTreeNode getRoot() {
//        return root;
//    }
//
//    public FolderFileEditor() {
//    }
//
//    public void openProject(CProject CProject) {
//        if (openCProjects.contains(CProject))
//            return;
//        openCProjects.add(CProject);
//        zipper.UnZip(CProject.getFile());
//    }
//
//    public void closeProject(CProject CProject) {
//        openCProjects.remove(CProject);
//
//        String targetPath = CProject.getFile().getAbsolutePath();
//        deleteFile(CProject.getFile());
//        File folder = new File(getNameWithoutExtension(targetPath));
//        if (folder.exists() && folder.isDirectory()) {
//            if (folder.listFiles() != null) {
//                zipper.Zip(folder);
//            } else zipper.Zip(folder);
//        } else if (folder.listFiles() != null) return;
//
//        deleteFile(folder);
//    }
//
//    public boolean deleteFile(File folder) {
//        if (folder.isFile()) {
//            return folder.delete();
//        } else {
//            if (folder.isDirectory()) {
//                for (File file : folder.listFiles()) {
//                    if (!deleteFile(file))
//                        return false;
//                }
//            }
//        }
//        return folder.delete();
//    }
//
//    public boolean createFile(CTreeNode node) {
//        ReentrantReadWriteLock.WriteLock writelock= lock.writeLock();
//        writelock.lock();
//        File file = new File(node.getFile().getAbsolutePath());
//        boolean check;
//
//        try {
//            if (node instanceof CFile) {
//                file = new File(node.getParent().getFile().getAbsolutePath() + "/" + node.getName() + ".txt");
//                check = file.createNewFile();
//                node.setFile(file);
//                writelock.unlock();
//                return check;
//            } else if (node instanceof CFolder) {
//                file = new File(node.getParent().getFile().getAbsolutePath() + "/" + node.getName());
//                check = file.mkdir();
//                node.setFile(file);
//                writelock.unlock();
//                return check;
//            } else if (node instanceof CProject) {
//                zipper.Zip(node.getFile());
//                node.setFile(new File(file.getAbsolutePath() + extension));
//                writelock.unlock();
//                return true;
//            } else if (node instanceof CPackage) {
//
//                CTreeNode parent = node.getParent();
//                if (!(parent instanceof CProject) && !(parent instanceof CPackage)) {
//                    writelock.unlock();
//                    return false;
//                }
//
//                while (!(parent instanceof CProject))
//                    parent = parent.getParent();
//
//                if (!openCProjects.contains(parent)) {
//                    writelock.unlock();
//                    return false;
//                }
//
//                file = new File(node.getParent().getFile().getAbsolutePath() + "/" + node.getName());
//                check = file.mkdir();
//                node.setFile(file);
//                writelock.unlock();
//                return check;
//            } else if (node instanceof CDiagram) {
//                file = new File(node.getParent().getFile().getAbsolutePath() + "/" + node.getName() + ".txt");
//                check = file.createNewFile();
//                node.setFile(file);
//                writelock.unlock();
//                return check;
//            }
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//        finally {
//            writelock.unlock();
//        }
//        return false;
//    }
//
//    public void discover() {
//        ReentrantReadWriteLock.WriteLock writelock= lock.writeLock();
//        writelock.lock();
//        System.out.println("Discovering");
//        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Checking for new files", new Date()));
//
//        File f = new File(settings.projectSaveLocation);
//
//        if (!f.exists()) {
//            JFileChooser chooser = new JFileChooser("C:\\");
//            chooser.setDialogTitle("Select default ProjectFactory save location");
//            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
//            chooser.showDialog(null, "Open");
//            settings.projectSaveLocation = chooser.getSelectedFile().getAbsolutePath();
//            f = new File(settings.projectSaveLocation);
//            Utils.saveSettings(settings);
//        }
//
//        CFolder temproot = new CFolder(f.getName());
//
//        openCProjects.clear();
//        CProjects.clear();
//        getFromFolder(f, temproot);
//
//        if (!temproot.equals(root)) {
//
//            root = temproot;
//            listeners.forEach((l) -> l.actionPerformed(new ActionEvent(this, 0, "root changed")));
//            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "CFile structure changed, creating new structure", new Date()));
//        } else
//            Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "CFile structure not changed", new Date()));
//
//        Utils.getMessageGenerator().publish(new Message(Message.Type.NOTIFICATION, "Checking finished", new Date()));
//        writelock.unlock();
//    }
//
//    private String getExtension(File file) {
//        int lastIndexOfDot = file.getName().lastIndexOf(".");
//        if (lastIndexOfDot == -1) return "";
//        return file.getName().substring(lastIndexOfDot);
//    }
//
//    private String getNameWithoutExtension(String path) {
//        int lastIndexOfDot = path.lastIndexOf(".");
//        return path.substring(0, lastIndexOfDot);
//    }
//
//    private boolean isOpened(String folderName) {
//        for (CProject CProject : CProjects) {
//            String name = getNameWithoutExtension(CProject.getFile().getName());
//            if (name.equals(folderName))
//                return true;
//        }
//        return false;
//    }
//
//    private void getFromFolder(File folder, CFolder current) {
//        if (folder.listFiles() == null) return;
//
//        for (File fileEntry : folder.listFiles()) {
//            if (getExtension(fileEntry).equals(extension)) {
//                CProject CProject = new CProject(getNameWithoutExtension(fileEntry.getName()), "");
//                CProject.setFile(fileEntry);
//                current.addChild(CProject);
//                CProjects.add(CProject);
//                openProject(CProject);
//            }
//        }
//
//        for (File fileEntry : folder.listFiles()) {
//            if (fileEntry.isHidden())
//                continue;
//            if (fileEntry.isDirectory()) {
//                if (isOpened(fileEntry.getName())) {
//                    CProject CProject = CProjects.stream().filter((p) -> (fileEntry.getAbsolutePath() + extension).equals(p.getFile().getAbsolutePath())).findFirst().get();
//                    openLikeProject(fileEntry, CProject);
//                    continue;
//                }
//                CFolder p = new CFolder(fileEntry.getName());
//                p.setFile(fileEntry);
//                current.addChild(p);
//                getFromFolder(fileEntry, p);
//            } else if (!getExtension(fileEntry).equals(extension)) {
//                current.addChild(new CFile(fileEntry.getName(), fileEntry));
//            }
//        }
//    }
//
//    private void openLikeProject(File folder, CTreeNode current) {
//        if (folder.listFiles() == null) return;
//
//        for (File fileEntry : folder.listFiles()) {
//            if (fileEntry.isHidden())
//                continue;
//            if (fileEntry.isDirectory()) {
//                CPackage p = new CPackage(fileEntry.getName());
//                p.setFile(fileEntry);
//                ((CTreeNodeComposite)current).addChild(p);
//                openLikeProject(fileEntry, p);
//            } else {
//                ((CTreeNodeComposite)current).addChild(new CDiagram(fileEntry.getName()));
//            }
//        }
//    }
//}
