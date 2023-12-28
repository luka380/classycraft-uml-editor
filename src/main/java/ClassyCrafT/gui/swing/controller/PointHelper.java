package ClassyCrafT.gui.swing.controller;

import java.awt.*;

public class PointHelper {
    private final Point comp;
    private Point point;
    private int distance = Integer.MAX_VALUE;

    private PointHelper(Point comp) {
        this.comp = comp;
    }

    public static PointHelper compMin(Point p) {
        return new PointHelper(p);
    }

    public Point getmin() {
        return point;
    }

    public PointHelper min(Point p, int cost) {
        int tempd = (int) comp.distance(p);
        tempd += cost;
        this.point = tempd < distance ? p : point;
        distance = Math.min(distance, tempd);
        return this;
    }
}
