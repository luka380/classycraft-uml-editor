package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;

/** The top left corner of an element. The model has its own type, so that it does not depend on AWT. */
public record Position(int x, int y) {

    /** Keeps the position on the drawing surface. */
    public Position {
        x = Math.clamp(x, 0, Limits.COORDINATE);
        y = Math.clamp(y, 0, Limits.COORDINATE);
    }

    public Position plus(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }
}
