package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.action.ActionId;
import io.github.luka380.classycraft.action.ActionManager;
import io.github.luka380.classycraft.action.Navigator;
import io.github.luka380.classycraft.command.CommandManager;
import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.EditorContext;
import io.github.luka380.classycraft.controller.FileController;
import io.github.luka380.classycraft.controller.ProjectController;
import io.github.luka380.classycraft.core.ApplicationFramework;
import io.github.luka380.classycraft.message.Message;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.MessageType;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.state.StateManager;
import io.github.luka380.classycraft.state.Tool;
import io.github.luka380.classycraft.view.dialog.SwingDialogs;
import io.github.luka380.classycraft.view.tree.ClassyTreeImplementation;
import io.github.luka380.classycraft.view.tree.ClassyTreeView;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.KeyStroke;
import javax.swing.MenuElement;
import javax.swing.MenuSelectionManager;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** The main window. It creates the controllers, because they need a window for their dialogs. */
public class MainFrame extends JFrame implements Navigator {

    private static final Dimension SIZE = new Dimension(1280, 800);
    private static final int TREE_WIDTH = 260;

    private final EditorContext context = new EditorContext();
    private final CommandManager commandManager;
    private final MessageGenerator messages;
    private final SwingDialogs dialogs;
    private final FileController files;
    private final StateManager stateManager;
    private final ActionManager actions;
    private final ClassyTreeImplementation tree;
    private final PackageView packageView;
    private final StatusBar statusBar = new StatusBar(context);
    private boolean refreshing;

    MainFrame(ApplicationFramework framework) {
        super("ClassyCraft");
        setName("main");
        ProjectExplorer explorer = framework.getRepository().getProjectExplorer();
        commandManager = framework.getCommandManager();
        messages = framework.getMessageGenerator();
        messages.addSubscriber(this::showMessage);
        dialogs = new SwingDialogs(this, framework.getElementFactory());

        ProjectController projects = new ProjectController(commandManager, messages, explorer, dialogs,
                framework.getSettings(), framework.getTemplateGallery());
        DiagramController diagrams = new DiagramController(commandManager, messages, dialogs,
                framework.getElementFactory());
        files = new FileController(commandManager, messages, explorer, dialogs, new SwingPrinter(),
                framework.getSettings(), framework.getSerializer(), framework.getTemplateGallery(), diagrams);
        stateManager = new StateManager(diagrams, messages);
        actions = new ActionManager(context, commandManager, messages, stateManager, projects, diagrams, files,
                this, dialogs::showAbout, this::exit);

        Menus menus = new Menus(actions);
        tree = new ClassyTreeImplementation(context, projects, this::open);
        ClassyTreeView treeView = tree.generateTree(explorer);
        tree.setMenu(menus.createTreeMenu());
        packageView = new PackageView(explorer, context, stateManager, diagrams, actions, menus.createDiagramMenu(),
                this);

        ToolPalette palette = new ToolPalette(stateManager);
        palette.setOrientation(SwingConstants.VERTICAL);
        setJMenuBar(menus.createMenuBar(palette::getAction));
        JPanel right = new JPanel(new BorderLayout());
        right.add(packageView, BorderLayout.CENTER);
        right.add(palette, BorderLayout.EAST);
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(treeView), right);
        split.setDividerLocation(TREE_WIDTH);
        add(menus.createToolBar(), BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        setKeys(treeView);
        explorer.addSubscriber(event -> refreshSoon());
        context.addSubscriber(c -> refreshTitle());
        setIconImages(Icons.APPLICATION.images());
        setSizeAndPlace();
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                exit();
            }
        });
        SystemIntegration.connect(this::exit, dialogs::showAbout, Icons.APPLICATION.images().getLast());
    }

    /** The window never starts larger than the screen. */
    private void setSizeAndPlace() {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(SIZE.width, screen.width), Math.min(SIZE.height, screen.height));
        setLocationRelativeTo(null);
    }

    private void setKeys(ClassyTreeView treeView) {
        getRootPane().registerKeyboardAction(e -> escape(), KeyStroke.getKeyStroke("ESCAPE"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        // The keyboards of a Mac call this key "delete". While the user types, the text field uses it.
        KeyStroke backspace = KeyStroke.getKeyStroke("BACK_SPACE");
        getRootPane().registerKeyboardAction(actions.get(ActionId.DELETE), backspace,
                JComponent.WHEN_IN_FOCUSED_WINDOW);
        // The tree has no use for these keys; the diagram has.
        Menus.passToMenus(treeView, Stream.of("ctrl", "meta").flatMap(modifier ->
                Stream.of("C", "V", "X", "A").map(key -> modifier + " " + key)));
        treeView.getInputMap().put(KeyStroke.getKeyStroke("DELETE"), ActionId.REMOVE);
        treeView.getInputMap().put(backspace, ActionId.REMOVE);
        treeView.getActionMap().put(ActionId.REMOVE, actions.get(ActionId.REMOVE));
        treeView.registerKeyboardAction(e -> context.getSelectedNode().ifPresent(this::open), "open",
                KeyStroke.getKeyStroke("ENTER"), JComponent.WHEN_FOCUSED);
    }

    /** This binding hides the one that Swing has for open menus, so it must close them itself. */
    private void escape() {
        MenuSelectionManager menus = MenuSelectionManager.defaultManager();
        List<MenuElement> open = List.of(menus.getSelectedPath());
        List<MenuElement> popups = open.stream().filter(JPopupMenu.class::isInstance).toList();
        if (popups.size() > 1) {
            // Only the submenu closes.
            menus.setSelectedPath(open.subList(0, open.indexOf(popups.getLast())).toArray(MenuElement[]::new));
        } else if (!open.isEmpty()) {
            menus.clearSelectedPath();
        } else {
            stateManager.setTool(Tool.SELECT);
        }
    }

    /** Opens a file that was given on the command line. */
    void openFile(Path file) {
        files.open(file).ifPresent(actions::openFirstPackage);
    }

    // ---- Navigator ----

    @Override
    public void select(ClassyNode node) {
        tree.select(node);
    }

    @Override
    public void open(ClassyNode node) {
        if (node.getProject().isEmpty()) {
            return;
        }
        tree.select(node);
        packageView.showNode(node);
        if (node instanceof PackageNode packageNode && packageNode.getDiagrams().isEmpty()) {
            messages.generate(SystemEvent.PACKAGE_HAS_NO_DIAGRAMS, node.getName());
        }
        if (node instanceof DiagramElement element) {
            context.getEditor().ifPresent(editor -> editor.getSelection().set(List.of(element)));
        }
    }

    // ---- what the user sees of messages and changes ----

    /** Notifications go to the status bar; warnings and errors must be read, so they get a window. */
    private void showMessage(Message message) {
        statusBar.show(message);
        if (message.type() != MessageType.NOTIFICATION) {
            boolean isError = message.type() == MessageType.ERROR;
            dialogs.showMessage(isError ? "Error" : "Warning", message.text(),
                    isError ? JOptionPane.ERROR_MESSAGE : JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Hundreds of elements can change at once; menus and title only need to follow the last change. */
    private void refreshSoon() {
        if (!refreshing) {
            refreshing = true;
            SwingUtilities.invokeLater(this::refresh);
        }
    }

    private void refresh() {
        refreshing = false;
        actions.refresh();
        refreshTitle();
    }

    private void refreshTitle() {
        Optional<Project> project = context.getProject();
        setTitle(project.map(p -> p.getName() + (p.isChanged() ? " *" : "") + " - ").orElse("") + "ClassyCraft");
    }

    private void exit() {
        stateManager.cancel();
        if (files.mayCloseAll()) {
            messages.generate(SystemEvent.APPLICATION_CLOSED);
            dispose();
        }
    }
}
