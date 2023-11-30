package ClassyCrafT.gui.swing.controller;

import ClassyCrafT.gui.swing.view.DiagramView;
import ClassyCrafT.gui.swing.view.ProjectView;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

public class FrameworkMouseListener implements MouseListener, MouseMotionListener {

    protected DiagramView diagramView;

    public FrameworkMouseListener(DiagramView diagramView) {
        this.diagramView = diagramView;
        this.diagramView.addMouseListener(this);
    }

    @Override
    public void mouseClicked(MouseEvent e) {

    }

    @Override
    public void mousePressed(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().MouseClicked(e);
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().MouseReleased(e);
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        ProjectView.stateManager.getCurrentState().MouseDragged(e);
    }

    @Override
    public void mouseMoved(MouseEvent e) {

    }
}
