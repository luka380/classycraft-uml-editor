package io.github.luka380.classycraft.view;

import java.util.Locale;

/**
 * Swing treats a text that starts with {@code <html>} as a web page and would even load pictures
 * for it. Names and descriptions can come from a stranger's file, so they are shown as they are.
 */
public final class PlainText {

    private PlainText() {
    }

    public static String of(String text) {
        return text.stripLeading().toLowerCase(Locale.ROOT).startsWith("<html") ? "\u200B" + text : text;
    }
}
