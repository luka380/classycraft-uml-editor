package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.ProjectView;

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
        ProjectView.stateManager.getCurrentState().MouseClicked(e, diagramView);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().MouseReleased(e, diagramView);
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().MouseDragged(e, diagramView);
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        ProjectView.stateManager.getCurrentState().MouseWheelChanged(e, diagramView);
    }
}
