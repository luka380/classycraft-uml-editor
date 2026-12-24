package io.github.luka380.classycraft.view.dialog;

import io.github.luka380.classycraft.repository.element.ElementStyle;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.stream.Stream;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/** The fields for colours, line and font. */
class StylePanel extends FormPanel {

    private final ColorButton line;
    private final ColorButton fill;
    private final JSpinner width;
    private final JComboBox<String> font;
    private final JSpinner size;

    StylePanel(ElementStyle style, boolean hasFill) {
        line = new ColorButton("line-color", style.lineColor());
        fill = new ColorButton("fill-color", style.fillColor());
        width = FormDialog.named(new JSpinner(new SpinnerNumberModel(style.lineWidth(), 1,
                ElementStyle.MAX_LINE_WIDTH, 1)), "line-width");
        size = FormDialog.named(new JSpinner(new SpinnerNumberModel(style.fontSize(), ElementStyle.MIN_FONT_SIZE,
                ElementStyle.MAX_FONT_SIZE, 1)), "font-size");
        // The font of the element comes first, because this computer may not have it.
        font = FormDialog.named(new JComboBox<>(Stream.concat(
                Stream.of(style.fontFamily(), Font.SANS_SERIF, Font.SERIF, Font.MONOSPACED),
                Arrays.stream(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()))
                .distinct().toArray(String[]::new)), "font");
        addRow("Line and text:", line);
        if (hasFill) {
            addRow("Background:", fill);
        }
        addRow("Line width:", width).addRow("Font:", font).addRow("Font size:", size);
    }

    ElementStyle read() {
        return new ElementStyle(line.color, fill.color, (int) width.getValue(), (String) font.getSelectedItem(),
                (int) size.getValue());
    }

    /** Shows a colour and lets the user choose another one. */
    private static final class ColorButton extends JButton {

        private int color;

        ColorButton(String name, int color) {
            this.color = color;
            setName(name);
            setIcon(new Swatch());
            showColor();
            addActionListener(e -> {
                Color chosen = JColorChooser.showDialog(this, "Choose a colour", new Color(this.color), false);
                if (chosen != null) {
                    this.color = chosen.getRGB() & 0xFFFFFF;
                    showColor();
                }
            });
        }

        private void showColor() {
            setText(String.format("#%06x", color));
            repaint();
        }

        private final class Swatch implements Icon {

            @Override
            public void paintIcon(Component component, Graphics g, int x, int y) {
                g.setColor(new Color(color));
                g.fillRect(x, y, getIconWidth(), getIconHeight());
                g.setColor(Color.GRAY);
                g.drawRect(x, y, getIconWidth() - 1, getIconHeight() - 1);
            }

            @Override
            public int getIconWidth() {
                return 28;
            }

            @Override
            public int getIconHeight() {
                return 14;
            }
        }
    }
}
