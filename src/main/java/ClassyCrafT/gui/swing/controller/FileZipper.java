package ClassyCrafT.gui.swing.controller;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * @author Luka Savic
 * @version 1.0
 * Please see {@link <a href="https://github.com/luka380/FileZipper.git">...</a>}
 * <p>
 * This class uses java.util.* and java.io.* to access the file system.
 * Used for creating zipped files and unzipping them, reformating .extension for zipped file
 * and opening zipped files with specified .extension
 * </p>
 */
public class FileZipper {

    /**
     * Field String extension is used to define .extension for folders to be zipped,
     * when zipped, file will have .extension specified in extension field, extension needs to have
     * a char '.' before extension name.
     */
    private String extension = ".zip";

    public FileZipper() {
    }

    /**
     * <p>
     * Zip method makes zipped file with specified extension, parameter file must be a directory
     * in order for Zip method to work, the zip file that will be created will be named with the name of the folder + extension global variable
     * and will be stored alongside folder to be zipped.
     * </p>
     *
     * @param file java.io.File with location to folder which should be zipped, parameter can't be a file, parameter must be a Directory.
     *             Global variable extension will be applied at the end of folder name before creation.
     * @since 1.0
     */
    public void Zip(File file) {
        if (!file.isDirectory())
            return;

        String path = file.getAbsolutePath();

        try (FileOutputStream fos = new FileOutputStream(path + extension); ZipOutputStream zos = new ZipOutputStream(fos)) {
            zipFolder(path, path, zos);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    /**
     * <p>
     * UnZip method takes zipped file with specified extension, parameter file must be zipped file with extension matching extension global variable
     * in order for UnZip method to work, the unzipped folder that will be created will be named with the name of the zipped file - extension global variable
     * and will be stored alongside file to be unzipped.
     * </p>
     *
     * @param file java.io.File with location to zipped file which should be unzipped, parameter can't be a directory, parameter must be a file with matching extension as the extension global variable.
     *             Global variable extension will be stripped at the end of zipped file name before creation.
     * @since 1.0
     */
    public void UnZip(File file) {
        String destDir = getNameWithoutExtension(file.getAbsolutePath());
        File destFolder = new File(destDir);
        if (destFolder.exists()) {
            destFolder.delete();
        }
        destFolder.mkdir();

        unZip(file, destDir);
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

    private String getExtension(File file) {
        int lastIndexOfDot = file.getName().lastIndexOf(".");
        if (lastIndexOfDot == -1) return "";
        return file.getName().substring(lastIndexOfDot);
    }

    private String getNameWithoutExtension(String path) {
        int lastIndexOfDot = path.lastIndexOf(".");
        return path.substring(0, lastIndexOfDot);
    }
}
