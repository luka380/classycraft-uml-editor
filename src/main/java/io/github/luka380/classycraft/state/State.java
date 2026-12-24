package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramEditor;

/**
 * State pattern: what the mouse does while a tool is chosen. A state only overrides the events it
 * reacts to; the others do nothing on purpose.
 */
public abstract class State {

    public void mousePressed(MouseInput input, DiagramEditor editor) {
        // Nothing by default; see the class comment.
    }

    public void mouseDragged(MouseInput input, DiagramEditor editor) {
        // Nothing by default; see the class comment.
    }

    public void mouseReleased(MouseInput input, DiagramEditor editor) {
        // Nothing by default; see the class comment.
    }

    /** @param rotation negative when the wheel is turned away from the user */
    public void mouseWheelMoved(MouseInput input, double rotation, DiagramEditor editor) {
        // Nothing by default; the canvas then scrolls.
    }

    /** Whether the wheel belongs to this tool instead of scrolling. */
    public boolean usesWheel() {
        return false;
    }

    /** Gives up what was begun, for example when the user presses Escape while dragging. */
    public void cancel() {
        // Nothing by default; see the class comment.
    }
}
