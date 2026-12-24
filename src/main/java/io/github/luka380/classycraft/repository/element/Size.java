package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;

/** The smallest size the user wants for an element. The element is still made to fit its text. */
public record Size(int width, int height) {

    /** Exactly as big as the text needs. */
    public static final Size AUTOMATIC = new Size(0, 0);

    public Size {
        width = Math.clamp(width, 0, Limits.SIZE);
        height = Math.clamp(height, 0, Limits.SIZE);
    }
}
