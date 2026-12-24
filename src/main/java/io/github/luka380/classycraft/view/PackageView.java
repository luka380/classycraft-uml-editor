package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.action.ActionId;
import io.github.luka380.classycraft.action.ActionManager;
import io.github.luka380.classycraft.action.Navigator;
import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.EditorContext;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.NodeEvent;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.ProjectExplorer;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.state.MouseInput;
import io.github.luka380.classycraft.state.StateManager;
import io.github.luka380.classycraft.state.Tool;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTabbedPane;

/**
 * The right side of the window: the open project or package and a tab for each of its diagrams.
 * Mediator pattern: tabs, tools and the current state only talk to each other through this class.
 */
public class PackageView extends JPanel implements DiagramView.Listener {

    private static final String EMPTY = "empty";
    private static final String TABS = "tabs";
    private static final double WHEEL_FACTOR = 1.1;

    private final EditorContext context;
    private final StateManager stateManager;
    private final DiagramController controller;
    private final ActionManager actions;
    private final JPopupMenu menu;
    private final Navigator navigator;
    /** True while the tabs change because of something other than a click on a tab. */
    private boolean updating;

    private final JLabel title = new JLabel();
    private final JLabel subtitle = new JLabel();
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JLabel hint = new JLabel();
    private final JPanel buttons = new JPanel(new FlowLayout());
    private final JTabbedPane tabs = new JTabbedPane();

    /**
     * @param menu      the context menu for the diagrams
     * @param navigator lets the tree follow when the user turns to another diagram
     */
    PackageView(ProjectExplorer explorer, EditorContext context, StateManager stateManager,
                DiagramController controller, ActionManager actions, JPopupMenu menu, Navigator navigator) {
        super(new BorderLayout());
        this.context = context;
        this.stateManager = stateManager;
        this.controller = controller;
        this.actions = actions;
        this.menu = menu;
        this.navigator = navigator;

        title.setName("open-title");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 15f));
        subtitle.setName("open-subtitle");
        subtitle.setForeground(new Color(0x4B5563));
        // On a line of its own, each text can be as long as the window and is shortened with dots after that.
        JPanel header = new JPanel(new GridLayout(0, 1));
        header.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        header.add(title);
        header.add(subtitle);

        tabs.setName("diagram-tabs");
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.addChangeListener(e -> tabChanged());
        content.add(createEmptyPage(), EMPTY);
        content.add(tabs, TABS);
        add(header, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        explorer.addSubscriber(event -> withoutFollowing(() -> update(event)));
        showNode(null);
    }

    private JPanel createEmptyPage() {
        hint.setName("empty-hint");
        hint.setAlignmentX(CENTER_ALIGNMENT);
        hint.setForeground(new Color(0x4B5563));
        Box box = Box.createVerticalBox();
        box.add(hint);
        box.add(Box.createVerticalStrut(10));
        box.add(buttons);
        JPanel page = new JPanel(new GridBagLayout());
        page.add(box);
        return page;
    }

    // ---- what is open ----

    /** Opens a node: a diagram with its tab, an element with the tab of its diagram. */
    void showNode(ClassyNode node) {
        withoutFollowing(() -> show(node));
    }

    private void withoutFollowing(Runnable change) {
        boolean before = updating;
        updating = true;
        change.run();
        updating = before;
    }

    private void show(ClassyNode node) {
        ClassyNode place = node;
        while (place != null && !(place instanceof PackageNode) && !(place instanceof Project)) {
            place = place.getParent();
        }
        if (place != context.getOpenNode().orElse(null) || place == null) {
            stateManager.cancel();
            closeTabs();
            context.setOpenNode((ClassyNodeComposite) place);
            if (place instanceof PackageNode packageNode) {
                packageNode.getDiagrams().forEach(this::addTab);
            }
        }
        for (ClassyNode wanted = node; wanted != null; wanted = wanted.getParent()) {
            int index = indexOf(wanted);
            if (index >= 0) {
                tabs.setSelectedIndex(index);
            }
        }
        refresh();
    }

    private void closeTabs() {
        List<DiagramView> views = views();
        tabs.removeAll();
        views.forEach(DiagramView::close);
    }

    private List<DiagramView> views() {
        return Arrays.stream(tabs.getComponents()).filter(DiagramView.class::isInstance)
                .map(DiagramView.class::cast).toList();
    }

    private void addTab(Diagram diagram) {
        List<Diagram> order = ((PackageNode) diagram.getParent()).getDiagrams();
        int index = Math.min(order.indexOf(diagram), tabs.getTabCount());
        tabs.insertTab(PlainText.of(diagram.getName()), Icons.DIAGRAM.icon(16),
                new DiagramView(diagram, this, menu), null, index);
    }

    private int indexOf(ClassyNode diagram) {
        for (int i = 0; i < tabs.getTabCount(); i++) {
            if (((DiagramView) tabs.getComponentAt(i)).getDiagram() == diagram) {
                return i;
            }
        }
        return -1;
    }

    private void tabChanged() {
        stateManager.cancel();
        DiagramView view = (DiagramView) tabs.getSelectedComponent();
        context.setEditor(view);
        if (!updating) {
            follow(view);
        }
    }

    /** Selects the diagram in the tree, unless it or something in it is selected already. */
    private void follow(DiagramView view) {
        ClassyNode node = context.getSelectedNode().orElse(null);
        while (node != null && node != view.getDiagram()) {
            node = node.getParent();
        }
        if (node == null) {
            navigator.select(view.getDiagram());
        }
    }

    private void update(NodeEvent event) {
        ClassyNodeComposite open = context.getOpenNode().orElse(null);
        if (open == null) {
            return;
        }
        switch (event.type()) {
            case CHILD_ADDED -> {
                if (event.source() == open && event.child() instanceof Diagram diagram) {
                    addTab(diagram);
                }
            }
            case CHILD_REMOVED -> {
                int index = indexOf(event.child());
                if (index >= 0) {
                    DiagramView view = (DiagramView) tabs.getComponentAt(index);
                    tabs.removeTabAt(index);
                    view.close();
                } else if (open == event.child() || !isInModel(open)) {
                    showNode(null);
                }
            }
            case CHANGED -> {
                int index = indexOf(event.source());
                if (index >= 0) {
                    tabs.setTitleAt(index, PlainText.of(event.source().getName()));
                }
            }
        }
        refresh();
    }

    /** False after a parent of the open package was deleted. */
    private static boolean isInModel(ClassyNode node) {
        return node.getProject().map(ClassyNode::getParent).isPresent();
    }

    private void refresh() {
        ClassyNodeComposite open = context.getOpenNode().orElse(null);
        show(title, open == null ? "Welcome" : open.getName());
        show(subtitle, describe(open));
        if (open == null) {
            showHint("Create a project or open one to begin.", ActionId.NEW_PROJECT, ActionId.OPEN);
        } else if (open instanceof Project) {
            showHint(open.getChildren().isEmpty() ? "This project has no packages yet."
                    : "Double-click a package in the tree to see its diagrams.", ActionId.ADD_PACKAGE);
        } else {
            showHint("This package has no diagrams yet.", ActionId.ADD_DIAGRAM);
        }
        cards.show(content, tabs.getTabCount() == 0 ? EMPTY : TABS);
    }

    private static void show(JLabel label, String text) {
        label.setText(PlainText.of(text));
        label.setToolTipText(text.isEmpty() ? null : PlainText.of(text));
    }

    private static String describe(ClassyNodeComposite open) {
        if (open == null) {
            return "";
        }
        String author = "Author: " + open.getProject().map(Project::getAuthor).orElse("");
        return open instanceof Project ? author
                : "Project: " + open.getProject().map(Project::getName).orElse("") + "   " + author;
    }

    private void showHint(String text, ActionId... ids) {
        if (text.equals(hint.getText())) {
            return;
        }
        hint.setText(text);
        buttons.removeAll();
        for (ActionId id : ids) {
            JButton button = new JButton(actions.get(id));
            button.setName("hint-" + id.name());
            buttons.add(button);
        }
        buttons.revalidate();
        buttons.repaint();
    }

    // ---- the mediator between tabs, tools and states ----

    @Override
    public void mousePressed(DiagramView view, MouseInput input) {
        follow(view);
        stateManager.getCurrentState().mousePressed(input, view);
    }

    @Override
    public void mouseDragged(DiagramView view, MouseInput input) {
        stateManager.getCurrentState().mouseDragged(input, view);
    }

    @Override
    public void mouseReleased(DiagramView view, MouseInput input) {
        stateManager.getCurrentState().mouseReleased(input, view);
    }

    @Override
    public boolean mouseWheelMoved(DiagramView view, MouseInput input, double rotation, boolean zoomKey) {
        if (zoomKey) {
            view.setZoom(view.getZoom() * Math.pow(WHEEL_FACTOR, -rotation), input.point());
            return true;
        }
        if (stateManager.getCurrentState().usesWheel()) {
            stateManager.getCurrentState().mouseWheelMoved(input, rotation, view);
            return true;
        }
        return false;
    }

    @Override
    public void toolDropped(DiagramView view, Tool tool, Point2D point) {
        stateManager.cancel();
        controller.insert(view.getDiagram(), InterclassType.valueOf(tool.name()),
                new Position((int) point.getX(), (int) point.getY()))
                .ifPresent(box -> view.getSelection().set(List.of(box)));
    }

    /** Selection and zoom belong to the view, so the actions and the status bar hear of them here. */
    @Override
    public void viewChanged(DiagramView view) {
        if (view == tabs.getSelectedComponent()) {
            context.setEditor(view);
        }
    }
}
