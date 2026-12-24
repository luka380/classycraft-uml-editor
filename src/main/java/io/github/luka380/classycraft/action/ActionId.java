package io.github.luka380.classycraft.action;

import static java.awt.event.InputEvent.SHIFT_DOWN_MASK;

import io.github.luka380.classycraft.view.Icons;
import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.KeyStroke;

/** Every command the user can choose from a menu, a toolbar or the keyboard. */
public enum ActionId {
    NEW_PROJECT("New project...", "Create a new project", Icons.NEW_PROJECT, KeyEvent.VK_N),
    OPEN("Open project...", "Open a project from a file", Icons.OPEN, KeyEvent.VK_O),
    SAVE("Save", "Save the project", Icons.SAVE, KeyEvent.VK_S),
    SAVE_AS("Save as...", "Save the project in another file", Icons.SAVE_AS, KeyEvent.VK_S, SHIFT_DOWN_MASK),
    LOAD_TEMPLATE("Insert template...", "Add a diagram from the template gallery to this one", Icons.TEMPLATE,
            KeyEvent.VK_T),
    SAVE_TEMPLATE("Save as template...", "Save this diagram in the template gallery", Icons.SAVE_TEMPLATE,
            KeyEvent.VK_T, SHIFT_DOWN_MASK),
    EXPORT_IMAGE("Export picture...", "Save this diagram as PNG, JPEG or GIF", Icons.IMAGE, KeyEvent.VK_E),
    EXPORT_JAVA("Export Java code...", "Write the whole project as Java classes", Icons.JAVA, KeyEvent.VK_J),
    PRINT("Print...", "Print this diagram", Icons.PRINT, KeyEvent.VK_P),
    EXIT("Exit", "Close ClassyCraft", Icons.EXIT, KeyEvent.VK_Q),

    ADD_PACKAGE("Add package...", "Add a package to the selected project or package", Icons.ADD_PACKAGE,
            KeyEvent.VK_P, SHIFT_DOWN_MASK),
    ADD_DIAGRAM("Add diagram...", "Add a diagram to the selected package", Icons.ADD_DIAGRAM,
            KeyEvent.VK_D, SHIFT_DOWN_MASK),
    RENAME("Rename...", "Rename the selected item of the tree", Icons.RENAME, KeyStroke.getKeyStroke("F2")),
    EDIT_AUTHOR("Change author...", "Change the author of the project", Icons.AUTHOR),
    EDIT_FOLDER("Change folder...", "Choose the folder for the files of the project", Icons.FOLDER),
    EDIT_DESCRIPTION("Diagram description...", "Describe this diagram", Icons.DESCRIPTION),
    REMOVE("Remove", "Remove the selected item of the tree; files on disk are kept", Icons.DELETE),

    UNDO("Undo", "Undo the last change", Icons.UNDO, KeyEvent.VK_Z),
    REDO("Redo", "Redo the last undone change", Icons.REDO, KeyEvent.VK_Y),
    CUT("Cut", "Cut the selected elements", Icons.CUT, KeyEvent.VK_X),
    COPY("Copy", "Copy the selected elements", Icons.COPY, KeyEvent.VK_C),
    PASTE("Paste", "Paste the copied elements into this diagram", Icons.PASTE, KeyEvent.VK_V),
    DUPLICATE("Duplicate", "Duplicate the selected elements", Icons.DUPLICATE, KeyEvent.VK_D),
    DELETE("Delete", "Delete the selected elements", Icons.DELETE, KeyStroke.getKeyStroke("DELETE")),
    SELECT_ALL("Select all", "Select every element of this diagram", null, KeyEvent.VK_A),
    EDIT_ELEMENT("Edit element...", "Change the selected element", Icons.EDIT, KeyStroke.getKeyStroke("F4")),
    EDIT_STYLE("Colours and font...", "Change the look of the selected elements", Icons.STYLE,
            KeyStroke.getKeyStroke("F7")),

    ALIGN_LEFT("Align left edges", "Line up the left edges of the selected elements", null),
    ALIGN_CENTER("Align centres horizontally", "Line up the selected elements in a column", null),
    ALIGN_RIGHT("Align right edges", "Line up the right edges of the selected elements", null),
    ALIGN_TOP("Align top edges", "Line up the top edges of the selected elements", null),
    ALIGN_MIDDLE("Align centres vertically", "Line up the selected elements in a row", null),
    ALIGN_BOTTOM("Align bottom edges", "Line up the bottom edges of the selected elements", null),
    DISTRIBUTE_HORIZONTALLY("Equal horizontal gaps", "Make the gaps between the selected elements equal", null),
    DISTRIBUTE_VERTICALLY("Equal vertical gaps", "Make the gaps between the selected elements equal", null),
    ROTATE("Rotate by 90°", "Rotate the selected elements clockwise", Icons.ROTATE, KeyEvent.VK_R),
    RESET_SIZE("Fit size to text", "Make the selected elements as large as their text needs", null),
    ARRANGE("Arrange diagram", "Place all elements in rows, parents above children", Icons.ARRANGE,
            KeyEvent.VK_L, SHIFT_DOWN_MASK),

    ZOOM_IN("Zoom in", "Show the diagram larger", Icons.ZOOM_IN, KeyEvent.VK_EQUALS),
    ZOOM_OUT("Zoom out", "Show the diagram smaller", Icons.ZOOM_OUT, KeyEvent.VK_MINUS),
    ZOOM_RESET("Actual size", "Show the diagram in its normal size", Icons.ZOOM_RESET, KeyEvent.VK_0),
    ZOOM_FIT("Zoom to fit", "Show the whole diagram", Icons.ZOOM_FIT, KeyEvent.VK_9),

    ABOUT("About ClassyCraft", "Who made this", Icons.ABOUT, KeyStroke.getKeyStroke("F1"));

    private final String label;
    private final String hint;
    private final Icons icon;
    private final KeyStroke keyStroke;

    ActionId(String label, String hint, Icons icon, KeyStroke keyStroke) {
        this.label = label;
        this.hint = hint;
        this.icon = icon;
        this.keyStroke = keyStroke;
    }

    ActionId(String label, String hint, Icons icon) {
        this(label, hint, icon, (KeyStroke) null);
    }

    /** With the usual shortcut key of the system: Ctrl, or Cmd on a Mac. */
    ActionId(String label, String hint, Icons icon, int keyCode) {
        this(label, hint, icon, keyCode, 0);
    }

    ActionId(String label, String hint, Icons icon, int keyCode, int modifiers) {
        this(label, hint, icon, KeyStroke.getKeyStroke(keyCode, shortcutMask() | modifiers));
    }

    private static int shortcutMask() {
        return GraphicsEnvironment.isHeadless() ? InputEvent.CTRL_DOWN_MASK
                : Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    }

    public String getLabel() {
        return label;
    }

    public String getHint() {
        return hint;
    }

    Icons getIcon() {
        return icon;
    }

    public KeyStroke getKeyStroke() {
        return keyStroke;
    }
}
