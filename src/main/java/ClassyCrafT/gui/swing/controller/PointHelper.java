package ClassyCrafT.gui.swing.controller;

import java.awt.*;

public class PointHelper {
    private Point point;
    private int distance = Integer.MAX_VALUE;
    private final Point comp;

    private PointHelper(Point comp) {
        this.comp = comp;
    }

    public static PointHelper compMin(Point p) {
        return new PointHelper(p);
    }

    public Point getmin() {
        return point;
    }

    public PointHelper min(Point p) {
        int tempd = (int) comp.distance(p);
        this.point = tempd < distance ? p : point;
        distance = Math.min(distance, tempd);
        return this;
    }
}
