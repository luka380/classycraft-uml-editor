package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.ProjectView;

import java.awt.*;
import java.awt.event.*;

public class FrameworkMouseListener implements MouseListener, MouseMotionListener, MouseWheelListener {

    protected DiagramView diagramView;

    public FrameworkMouseListener(DiagramView diagramView) {
        this.diagramView = diagramView;
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().mouseClicked(transform(e), diagramView);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().mouseReleased(transform(e), diagramView);
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().mouseDragged(transform(e), diagramView);
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        ProjectView.stateManager.getCurrentState().mouseWheelChanged(e, diagramView);
    }

    private MouseEvent transform(MouseEvent e) {
        Point y = diagramView.transform(e.getPoint());
        return new MouseEvent((Component) e.getSource(), e.getID(), e.getWhen(), e.getModifiersEx(), y.x, y.y, e.getClickCount(), e.isPopupTrigger());
    }
}
