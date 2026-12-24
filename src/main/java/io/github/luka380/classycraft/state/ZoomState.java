package io.github.luka380.classycraft.state;

import io.github.luka380.classycraft.controller.DiagramEditor;

/** Zooms around the place of the mouse. */
class ZoomState extends State {

    private static final double CLICK_FACTOR = 1.25;
    private static final double WHEEL_FACTOR = 1.1;

    @Override
    public void mousePressed(MouseInput input, DiagramEditor editor) {
        double factor = input.extend() ? 1 / CLICK_FACTOR : CLICK_FACTOR;
        editor.setZoom(editor.getZoom() * factor, input.point());
    }

    @Override
    public boolean usesWheel() {
        return true;
    }

    @Override
    public void mouseWheelMoved(MouseInput input, double rotation, DiagramEditor editor) {
        editor.setZoom(editor.getZoom() * Math.pow(WHEEL_FACTOR, -rotation), input.point());
    }
}
