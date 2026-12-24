package io.github.luka380.classycraft.controller;

/** The ways to line up the selected boxes. */
public enum Alignment {
    LEFT("Align left edges"),
    CENTER("Align centres horizontally"),
    RIGHT("Align right edges"),
    TOP("Align top edges"),
    MIDDLE("Align centres vertically"),
    BOTTOM("Align bottom edges");

    private final String label;

    Alignment(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
