package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.DiagramEditor;
import io.github.luka380.classycraft.painter.InterclassPainter;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Size;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Selects elements with a click or a lasso. Selected elements can be dragged, and a single box can
 * be resized at its corner. A double click opens the editor.
 */
class SelectState extends State {

    private static final Color LASSO = new Color(0x4EB0DB);

    private final DiagramController controller;
    private DiagramEditor activeEditor;
    private Point2D lassoStart;
    private MoveGesture move;
    private Interclass resized;
    private Size sizeBefore;

    SelectState(DiagramController controller) {
        this.controller = controller;
    }

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        cancel();
        activeEditor = editor;
        if (startResize(input, editor)) {
            return;
        }
        Optional<DiagramElement> hit = editor.getScene().elementAt(input.point());
        if (hit.isEmpty()) {
            lassoStart = input.point();
            if (!input.extend()) {
                editor.getSelection().clear();
            }
            return;
        }
        DiagramElement element = hit.get();
        if (input.clicks() == 2) {
            controller.edit(element);
            return;
        }
        if (input.extend()) {
            editor.getSelection().toggle(element);
            return;
        }
        if (!editor.getSelection().contains(element)) {
            editor.getSelection().set(List.of(element));
        }
        List<Interclass> boxes = editor.getSelection().getInterclasses();
        if (!boxes.isEmpty()) {
            move = new MoveGesture(controller, editor, boxes, input.point());
        }
    }

    private boolean startResize(MouseInput input, DiagramEditor editor) {
        Set<DiagramElement> selected = editor.getSelection().getElements();
        if (selected.size() == 1 && selected.iterator().next() instanceof Interclass box
                && editor.getScene().painterOf(box).getResizeHandle().contains(input.point())) {
            resized = box;
            sizeBefore = box.getSize();
            return true;
        }
        return false;
    }

    @Override
    public void mouseDragged(MouseInput input, DiagramEditor editor) {
        if (resized != null) {
            InterclassPainter painter = editor.getScene().painterOf(resized);
            Point2D size = painter.toLocalSize(input.point());
            resized.setSize(new Size((int) Math.round(size.getX()), (int) Math.round(size.getY())));
        } else if (move != null) {
            move.dragTo(input.point());
        } else if (lassoStart != null) {
            Rectangle2D area = lasso(input.point());
            editor.setOverlay(g -> paintLasso(g, area));
        }
    }

    @Override
    public void mouseReleased(MouseInput input, DiagramEditor editor) {
        if (resized != null) {
            finishResize();
        } else if (move != null) {
            MoveGesture finished = move;
            move = null;
            finished.finish();
        } else if (lassoStart != null) {
            editor.getSelection().add(editor.getScene().elementsIn(lasso(input.point())));
        }
        lassoStart = null;
        editor.setOverlay(null);
    }

    /** The size goes back first, so that the command sees the element as it was before the drag. */
    private void finishResize() {
        Interclass box = resized;
        Size size = box.getSize();
        resized = null;
        box.setSize(sizeBefore);
        if (!size.equals(sizeBefore)) {
            controller.resize(box, size);
        }
    }

    @Override
    public void cancel() {
        if (resized != null) {
            resized.setSize(sizeBefore);
            resized = null;
        }
        if (move != null) {
            move.cancel();
            move = null;
        }
        lassoStart = null;
        if (activeEditor != null) {
            activeEditor.setOverlay(null);
            activeEditor = null;
        }
    }

    private Rectangle2D lasso(Point2D corner) {
        Rectangle2D area = new Rectangle2D.Double();
        area.setFrameFromDiagonal(lassoStart, corner);
        return area;
    }

    private static void paintLasso(Graphics2D g, Rectangle2D area) {
        Composite before = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25f));
        g.setColor(LASSO);
        g.fill(area);
        g.setComposite(before);
        g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[] {5f}, 0f));
        g.draw(area);
    }
}
