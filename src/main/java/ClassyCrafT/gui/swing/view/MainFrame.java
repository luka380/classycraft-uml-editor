package ClassyCrafT.gui.swing.view;

import ClassyCrafT.Project_Explorer.FolderFileEditor;

import javax.swing.*;
import java.awt.*;
import java.io.File;

public class MainFrame extends JFrame {
    private static MainFrame instance;

    private MainFrame(){
    }

    private void initialize(){
        Toolkit kit = Toolkit.getDefaultToolkit();
        Dimension screenSize = kit.getScreenSize();
        int screenHeight = screenSize.height;
        int screenWidth = screenSize.width;
        setSize(screenWidth / 2, screenHeight / 2);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("ClassyCrafT");

        MyMenyBar menu = new MyMenyBar();
        setJMenuBar(menu);

        MyToolBar toolBar = new MyToolBar();
        add(toolBar, BorderLayout.NORTH);


        ProjectExplorerView projectExplorerView = new ProjectExplorerView();
//        projectExplorerView.startPeriodicCheck();

        JScrollPane scroll = new JScrollPane(projectExplorerView);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scroll, null);
        split.setOneTouchExpandable(true);
        split.setResizeWeight(1);
        split.setDividerLocation(0);
        split.setPreferredSize(new Dimension(300, 1000));

        add(split, BorderLayout.WEST);
    }

    public static MainFrame getInstance()
    {
        if(instance == null)
        {
            instance = new MainFrame();
            instance.initialize();
        }
        return instance;
    }
}
