package io.github.luka380.classycraft.repository.element;

import io.github.luka380.classycraft.repository.Limits;
import io.github.luka380.classycraft.repository.Names;
import io.github.luka380.classycraft.repository.ValidationException;

/**
 * The look of an element.
 *
 * @param lineColor  colour of the border and the text as 0xRRGGBB
 * @param fillColor  background colour as 0xRRGGBB
 * @param lineWidth  1 to 10
 * @param fontFamily name of the font; an unknown font is shown with a standard one
 * @param fontSize   6 to 72
 */
public record ElementStyle(int lineColor, int fillColor, int lineWidth, String fontFamily, int fontSize) {

    public static final int MAX_LINE_WIDTH = 10;
    public static final int MIN_FONT_SIZE = 6;
    public static final int MAX_FONT_SIZE = 72;
    public static final ElementStyle DEFAULT = new ElementStyle(0x1F2937, 0xFFFFFF, 1, "SansSerif", 13);

    public ElementStyle {
        lineColor &= 0xFFFFFF;
        fillColor &= 0xFFFFFF;
        requireBetween(lineWidth, 1, MAX_LINE_WIDTH, "line width");
        requireBetween(fontSize, MIN_FONT_SIZE, MAX_FONT_SIZE, "font size");
        if (fontFamily == null || fontFamily.isBlank()) {
            throw new ValidationException("The font cannot be empty.");
        }
        Names.requireText(fontFamily, "font name", Limits.NAME_LENGTH);
    }

    private static void requireBetween(int value, int minimum, int maximum, String what) {
        if (value < minimum || value > maximum) {
            throw new ValidationException(
                    "The " + what + " must be between " + minimum + " and " + maximum + ".");
        }
    }
}
