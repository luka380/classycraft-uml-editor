package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.awt.Point;
import java.util.List;
import java.util.Optional;

/** Moves the box under the mouse, with all others if it is selected. Empty space moves the view. */
class MoveState extends State {

    private final DiagramController controller;
    private MoveGesture move;
    private Point lastPoint;

    MoveState(DiagramController controller) {
        this.controller = controller;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        cancel();
        Optional<Interclass> hit = editor.getScene().interclassAt(input.point());
        if (hit.isEmpty()) {
            lastPoint = input.onScreen();
            return;
        }
        if (!editor.getSelection().contains(hit.get())) {
            editor.getSelection().set(List.of(hit.get()));
        }
        move = new MoveGesture(controller, editor, editor.getSelection().getInterclasses(), input.point());
    }

    @Override
    public void mouseDragged(MouseInput input, DiagramEditor editor) {
        if (move != null) {
            move.dragTo(input.point());
        } else if (lastPoint != null) {
            editor.pan(lastPoint.x - input.onScreen().x, lastPoint.y - input.onScreen().y);
            lastPoint = input.onScreen();
        }
    }

    @Override
    public void mouseReleased(MouseInput input, DiagramEditor editor) {
        lastPoint = null;
        if (move != null) {
            MoveGesture finished = move;
            move = null;
            finished.finish();
        }
    }

    @Override
    public void cancel() {
        lastPoint = null;
        if (move != null) {
            move.cancel();
            move = null;
        }
    }
}
