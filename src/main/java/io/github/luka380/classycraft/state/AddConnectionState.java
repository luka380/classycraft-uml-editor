package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.message.MessageGenerator;
import io.github.luka380.classycraft.message.SystemEvent;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.geom.Line2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Optional;

/** Draws a connection from one box to another. The line follows the mouse. */
class AddConnectionState extends State {

    private static final Color LINE = new Color(0x2563EB);

    private final DiagramController controller;
    private final MessageGenerator messages;
    private final ConnectionType type;
    private Interclass from;
    private DiagramEditor activeEditor;
    private boolean pressed;

    AddConnectionState(DiagramController controller, MessageGenerator messages, ConnectionType type) {
        this.controller = controller;
        this.messages = messages;
        this.type = type;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        activeEditor = editor;
        pressed = true;
        from = editor.getScene().interclassAt(input.point()).orElse(null);
    }

    @Override
    public void mouseDragged(MouseInput input, DiagramEditor editor) {
        if (from != null) {
            Rectangle2D box = editor.getScene().painterOf(from).getShape().getBounds2D();
            Line2D line = new Line2D.Double(box.getCenterX(), box.getCenterY(),
                    input.point().getX(), input.point().getY());
            editor.setOverlay(g -> {
                g.setColor(LINE);
                g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                        new float[] {6f, 4f}, 0f));
                g.draw(line);
            });
        }
    }

    @Override
    public void mouseReleased(MouseInput input, DiagramEditor editor) {
        if (!pressed) {
            return;
        }
        Interclass start = from;
        cancel();
        Optional<Interclass> end = editor.getScene().interclassAt(input.point());
        if (start == null || end.isEmpty()) {
            messages.generate(SystemEvent.ACTION_NOT_ALLOWED,
                    "Drag from one element to another to connect them.");
            return;
        }
        controller.connect(editor.getDiagram(), type, start, end.get())
                .ifPresent(connection -> editor.getSelection().set(List.of(connection)));
    }

    @Override
    public void cancel() {
        from = null;
        pressed = false;
        if (activeEditor != null) {
            activeEditor.setOverlay(null);
            activeEditor = null;
        }
    }
}
