package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.Generalization;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Position;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Works out new positions for boxes. It changes nothing itself. */
final class Arranger {

    private static final double GAP_X = 70;
    private static final double GAP_Y = 90;
    private static final double MARGIN = 40;
    private static final double ROW_WIDTH = 1400;

    private final DiagramScene scene;

    Arranger(Diagram diagram) {
        scene = new DiagramScene(diagram);
    }

    private Rectangle2D area(Interclass box) {
        return scene.painterOf(box).getShape().getBounds2D();
    }

    /** The position that brings the visible top left corner of a box, also a rotated one, to a point. */
    private Position positionFor(Interclass box, double x, double y) {
        Rectangle2D area = area(box);
        return box.getPosition().plus((int) Math.round(x - area.getX()), (int) Math.round(y - area.getY()));
    }

    Map<Interclass, Position> align(Collection<Interclass> boxes, Alignment alignment) {
        Rectangle2D all = boxes.stream().map(this::area).reduce(Rectangle2D::createUnion).orElseThrow();
        Map<Interclass, Position> result = new LinkedHashMap<>();
        for (Interclass box : boxes) {
            Rectangle2D area = area(box);
            double x = switch (alignment) {
                case LEFT -> all.getX();
                case CENTER -> all.getCenterX() - area.getWidth() / 2;
                case RIGHT -> all.getMaxX() - area.getWidth();
                default -> area.getX();
            };
            double y = switch (alignment) {
                case TOP -> all.getY();
                case MIDDLE -> all.getCenterY() - area.getHeight() / 2;
                case BOTTOM -> all.getMaxY() - area.getHeight();
                default -> area.getY();
            };
            result.put(box, positionFor(box, x, y));
        }
        return result;
    }

    /** Makes the gaps between the boxes equal. The outermost boxes stay where they are. */
    Map<Interclass, Position> distribute(Collection<Interclass> boxes, boolean horizontally) {
        List<Interclass> sorted = new ArrayList<>(boxes);
        sorted.sort(Comparator.comparingDouble(b -> start(area(b), horizontally)));
        double first = start(area(sorted.getFirst()), horizontally);
        double end = sorted.stream().mapToDouble(b -> start(area(b), horizontally) + length(area(b), horizontally))
                .max().orElseThrow();
        double used = sorted.stream().mapToDouble(b -> length(area(b), horizontally)).sum();
        double gap = (end - first - used) / (sorted.size() - 1);
        Map<Interclass, Position> result = new LinkedHashMap<>();
        double next = first;
        for (Interclass box : sorted) {
            Rectangle2D area = area(box);
            result.put(box, positionFor(box, horizontally ? next : area.getX(), horizontally ? area.getY() : next));
            next += length(area, horizontally) + gap;
        }
        return result;
    }

    private static double start(Rectangle2D area, boolean horizontally) {
        return horizontally ? area.getX() : area.getY();
    }

    private static double length(Rectangle2D area, boolean horizontally) {
        return horizontally ? area.getWidth() : area.getHeight();
    }

    /** Puts parents above their children and everything into rows without overlaps. */
    Map<Interclass, Position> arrange() {
        Map<Interclass, List<Interclass>> parents = new HashMap<>();
        for (Connection connection : scene.getDiagram().getConnections()) {
            if (connection instanceof Generalization) {
                parents.computeIfAbsent(connection.getFrom(), k -> new ArrayList<>()).add(connection.getTo());
            }
        }
        Map<Integer, List<Interclass>> rows = new TreeMap<>();
        Map<Interclass, Integer> levels = levels(scene.getDiagram().getInterclasses(), parents);
        scene.getDiagram().getInterclasses()
                .forEach(box -> rows.computeIfAbsent(levels.get(box), k -> new ArrayList<>()).add(box));

        Map<Interclass, Position> result = new LinkedHashMap<>();
        Map<Interclass, Double> centers = new HashMap<>();
        double y = MARGIN;
        for (List<Interclass> row : rows.values()) {
            row.sort(Comparator.comparingDouble(box -> parents.getOrDefault(box, List.of()).stream()
                    .mapToDouble(centers::get).average().orElse(area(box).getCenterX())));
            double x = MARGIN;
            double height = 0;
            for (Interclass box : row) {
                Rectangle2D area = area(box);
                if (x > MARGIN && x + area.getWidth() > ROW_WIDTH) {
                    x = MARGIN;
                    y += height + GAP_Y;
                    height = 0;
                }
                result.put(box, positionFor(box, x, y));
                centers.put(box, x + area.getWidth() / 2);
                x += area.getWidth() + GAP_X;
                height = Math.max(height, area.getHeight());
            }
            y += height + GAP_Y;
        }
        return result;
    }

    /** The length of the longest way up. Repeats until nothing changes; there are no circles. */
    private static Map<Interclass, Integer> levels(List<Interclass> boxes, Map<Interclass, List<Interclass>> parents) {
        Map<Interclass, Integer> levels = new HashMap<>();
        boxes.forEach(box -> levels.put(box, 0));
        boolean changed = true;
        while (changed) {
            changed = false;
            for (Map.Entry<Interclass, List<Interclass>> entry : parents.entrySet()) {
                int level = entry.getValue().stream().mapToInt(levels::get).max().orElse(-1) + 1;
                changed |= levels.put(entry.getKey(), level) != level;
            }
        }
        return levels;
    }
}
