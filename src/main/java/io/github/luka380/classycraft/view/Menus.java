package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.action.ActionId;
import io.github.luka380.classycraft.action.ActionManager;
import io.github.luka380.classycraft.state.Tool;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;

/** Builds the menu bar, the context menus and the main toolbar from the same actions. */
final class Menus {

    /** Stands for a line between two groups. */
    private static final ActionId LINE = null;

    private static final ActionId[] ARRANGE = {ActionId.ALIGN_LEFT, ActionId.ALIGN_CENTER, ActionId.ALIGN_RIGHT,
        LINE, ActionId.ALIGN_TOP, ActionId.ALIGN_MIDDLE, ActionId.ALIGN_BOTTOM,
        LINE, ActionId.DISTRIBUTE_HORIZONTALLY, ActionId.DISTRIBUTE_VERTICALLY,
        LINE, ActionId.ROTATE, ActionId.RESET_SIZE, LINE, ActionId.ARRANGE};

    private final ActionManager actions;

    Menus(ActionManager actions) {
        this.actions = actions;
    }

    /** @param tools the actions of the tool palette */
    JMenuBar createMenuBar(Function<Tool, Action> tools) {
        JMenuBar bar = new JMenuBar();
        JMenu file = menu("File", ActionId.NEW_PROJECT, ActionId.OPEN, LINE, ActionId.SAVE, ActionId.SAVE_AS, LINE,
                ActionId.EXPORT_IMAGE, ActionId.EXPORT_JAVA, ActionId.PRINT);
        if (!SystemIntegration.hasQuitMenu()) {
            fill(file::add, file::addSeparator, LINE, ActionId.EXIT);
        }
        bar.add(file);
        bar.add(menu("Edit", ActionId.UNDO, ActionId.REDO, LINE, ActionId.CUT, ActionId.COPY, ActionId.PASTE,
                ActionId.DUPLICATE, ActionId.DELETE, LINE, ActionId.SELECT_ALL, LINE, ActionId.EDIT_ELEMENT,
                ActionId.EDIT_STYLE));
        bar.add(menu("Project", ActionId.ADD_PACKAGE, ActionId.ADD_DIAGRAM, LINE, ActionId.RENAME, ActionId.REMOVE,
                LINE, ActionId.EDIT_AUTHOR, ActionId.EDIT_FOLDER));
        JMenu diagram = menu("Diagram", ActionId.EDIT_DESCRIPTION, LINE, ActionId.LOAD_TEMPLATE,
                ActionId.SAVE_TEMPLATE, LINE);
        fill(diagram::add, diagram::addSeparator, ARRANGE);
        bar.add(diagram);
        bar.add(createToolMenu(tools));
        bar.add(menu("View", ActionId.ZOOM_IN, ActionId.ZOOM_OUT, ActionId.ZOOM_RESET, ActionId.ZOOM_FIT));
        bar.add(menu("Help", ActionId.ABOUT));
        return bar;
    }

    private JMenu menu(String title, ActionId... ids) {
        JMenu menu = new JMenu(title);
        menu.setName("menu-" + title);
        fill(menu::add, menu::addSeparator, ids);
        return menu;
    }

    private static JMenu createToolMenu(Function<Tool, Action> tools) {
        JMenu menu = new JMenu("Tools");
        menu.setName("menu-Tools");
        for (Tool tool : Tool.values()) {
            JMenuItem item = new JRadioButtonMenuItem(tools.apply(tool));
            item.setToolTipText(null);
            menu.add(item);
        }
        return menu;
    }

    JPopupMenu createTreeMenu() {
        return popup("tree-menu", ActionId.ADD_PACKAGE, ActionId.ADD_DIAGRAM, LINE, ActionId.RENAME, ActionId.REMOVE,
                LINE, ActionId.EDIT_AUTHOR, ActionId.EDIT_FOLDER, LINE, ActionId.SAVE, ActionId.SAVE_AS,
                ActionId.EXPORT_JAVA);
    }

    JPopupMenu createDiagramMenu() {
        JPopupMenu popup = popup("diagram-menu", ActionId.EDIT_ELEMENT, ActionId.EDIT_STYLE, LINE, ActionId.CUT,
                ActionId.COPY, ActionId.PASTE, ActionId.DUPLICATE, ActionId.DELETE, LINE, ActionId.SELECT_ALL);
        popup.add(menu("Arrange", ARRANGE));
        popup.addSeparator();
        popup.add(item(ActionId.EDIT_DESCRIPTION));
        return popup;
    }

    private JPopupMenu popup(String name, ActionId... ids) {
        JPopupMenu popup = new JPopupMenu();
        popup.setName(name);
        fill(popup::add, popup::addSeparator, ids);
        return popup;
    }

    private void fill(Consumer<JMenuItem> add, Runnable addLine, ActionId... ids) {
        for (ActionId id : ids) {
            if (id == LINE) {
                addLine.run();
            } else {
                add.accept(item(id));
            }
        }
    }

    private JMenuItem item(ActionId id) {
        JMenuItem item = new JMenuItem(actions.get(id));
        item.setName("item-" + id.name());
        item.setToolTipText(null);
        return item;
    }

    JToolBar createToolBar() {
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        List<List<ActionId>> groups = List.of(
                List.of(ActionId.NEW_PROJECT, ActionId.OPEN, ActionId.SAVE),
                List.of(ActionId.ADD_PACKAGE, ActionId.ADD_DIAGRAM, ActionId.RENAME, ActionId.EDIT_AUTHOR,
                        ActionId.REMOVE),
                List.of(ActionId.UNDO, ActionId.REDO),
                List.of(ActionId.CUT, ActionId.COPY, ActionId.PASTE),
                List.of(ActionId.EDIT_ELEMENT, ActionId.EDIT_STYLE, ActionId.ROTATE, ActionId.ARRANGE,
                        ActionId.LOAD_TEMPLATE),
                List.of(ActionId.ZOOM_OUT, ActionId.ZOOM_RESET, ActionId.ZOOM_IN, ActionId.ZOOM_FIT),
                List.of(ActionId.EXPORT_IMAGE, ActionId.EXPORT_JAVA, ActionId.PRINT));
        for (List<ActionId> group : groups) {
            if (bar.getComponentCount() > 0) {
                bar.addSeparator();
            }
            group.stream().map(this::button).forEach(bar::add);
        }
        return bar;
    }

    private JButton button(ActionId id) {
        JButton button = new JButton(actions.get(id));
        button.setName("button-" + id.name());
        button.setHideActionText(true);
        button.setFocusable(false);
        return button;
    }

    /** Lets the given keys of a component go on to the menu bar instead of being used up. */
    static void passToMenus(JComponent component, Stream<String> keys) {
        keys.map(KeyStroke::getKeyStroke).forEach(key -> component.getInputMap().put(key, "none"));
    }
}
