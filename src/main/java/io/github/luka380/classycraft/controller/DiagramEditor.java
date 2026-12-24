package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.util.Collection;
import java.util.function.Consumer;

/** An open diagram as the states and actions see it. The view implements it. */
public interface DiagramEditor {

    Diagram getDiagram();

    DiagramScene getScene();

    Selection getSelection();

    /** Draws something on top of the diagram for a moment, such as a lasso; {@code null} removes it. */
    void setOverlay(Consumer<Graphics2D> overlay);

    double getZoom();

    /** @param anchor the point of the diagram that stays in its place, or {@code null} for the middle */
    void setZoom(double zoom, Point2D anchor);

    /** Shows the whole diagram, as large as possible and in the middle. */
    void zoomToFit();

    /** Moves the visible part until these elements can be seen. The zoom stays the same. */
    void reveal(Collection<DiagramElement> elements);

    /** Moves the visible part by a distance in pixels. */
    void pan(int dx, int dy);
}
