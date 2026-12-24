package io.github.luka380.classycraft.state;

import java.awt.Point;
import java.awt.geom.Point2D;

/**
 * A mouse event, translated for the states.
 *
 * @param point    the place in the diagram, whatever the zoom is
 * @param onScreen the place in the visible part of the canvas, in pixels
 * @param clicks   2 for a double click
 * @param extend   whether Shift, Ctrl or Cmd is held to add to the selection
 */
public record MouseInput(Point2D point, Point onScreen, int clicks, boolean extend) {
}
