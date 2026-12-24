package io.github.luka380.classycraft.view;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import javax.swing.Icon;

/**
 * All pictures of the application. They are drawn by this class on a grid of 24 by 24, so they are
 * sharp in every size and nobody else holds rights to them.
 */
public enum Icons {
    APPLICATION(p -> {
        p.fill(round(1, 1, 22, 22, 6), color(0x2563EB));
        p.fill(round(5, 4.5, 14, 6, 1.5), color(0xFFFFFF));
        p.fill(round(5, 14.5, 6, 5, 1.5), color(0xFFFFFF));
        p.fill(round(13, 14.5, 6, 5, 1.5), color(0xFFFFFF));
        p.ink(color(0xFFFFFF)).line(8, 14, 8, 12.5, 16, 12.5, 16, 14).line(12, 12.5, 12, 11);
    }),
    EXPLORER(p -> p.fill(folder(), color(0xFDE68A)).draw(folder())),
    PROJECT(p -> p.fill(round(3, 4, 18, 16, 2.5), color(0xBFDBFE)).draw(round(3, 4, 18, 16, 2.5))
            .line(3, 9, 21, 9).line(8, 13, 16, 13).line(8, 16, 13, 16)),
    PACKAGE(p -> p.fill(rectangle(3, 8, 18, 12), color(0xFED7AA)).draw(rectangle(3, 8, 18, 12))
            .fill(rectangle(3, 4, 9, 4), color(0xFDBA74)).draw(rectangle(3, 4, 9, 4))),
    DIAGRAM(p -> p.fill(rectangle(7, 3, 10, 6), color(0xDDD6FE)).draw(rectangle(7, 3, 10, 6))
            .draw(rectangle(2.5, 15, 8, 6)).draw(rectangle(13.5, 15, 8, 6))
            .line(12, 9, 12, 12).line(6.5, 15, 6.5, 12, 17.5, 12, 17.5, 15)),
    CLASS(p -> p.letter("C", color(0x2563EB))),
    INTERFACE(p -> p.letter("I", color(0x059669))),
    ENUM(p -> p.letter("E", color(0xD97706))),
    AGGREGATION(p -> p.line(8, 16, 20, 4).fill(diamond(), color(0xFFFFFF)).draw(diamond())),
    COMPOSITION(p -> p.line(8, 16, 20, 4).fill(diamond(), IconPen.INK).draw(diamond())),
    DEPENDENCY(p -> p.line(4, 20, 7, 17).line(9.5, 14.5, 12.5, 11.5).line(15, 9, 20, 4).line(13, 4, 20, 4, 20, 11)),
    GENERALIZATION(p -> p.line(4, 20, 14, 10).draw(polygon(20, 4, 17, 13, 11, 7))),

    NEW_PROJECT(p -> p.draw(page()).line(12, 10, 12, 17).line(8.5, 13.5, 15.5, 13.5)),
    ADD_PACKAGE(p -> p.draw(rectangle(3, 8, 18, 12)).draw(rectangle(3, 4, 9, 4)).line(12, 10.5, 12, 17.5)
            .line(8.5, 14, 15.5, 14)),
    ADD_DIAGRAM(p -> p.draw(rectangle(3, 4, 18, 16)).line(12, 8, 12, 16).line(8, 12, 16, 12)),
    OPEN(p -> p.draw(folder()).line(3, 11, 21, 11)),
    SAVE(p -> p.draw(polygon(4, 4, 16.5, 4, 20, 7.5, 20, 20, 4, 20)).draw(rectangle(8, 13, 8, 7))
            .draw(rectangle(8, 4, 7, 5))),
    SAVE_AS(p -> p.line(11, 20, 4, 20, 4, 4, 16.5, 4, 20, 7.5, 20, 10).draw(rectangle(8, 4, 7, 5))
            .draw(polygon(13, 20, 13.7, 17, 19.5, 11.2, 21.8, 13.5, 16, 19.3))),
    TEMPLATE(p -> p.draw(rectangle(3, 4, 18, 16)).draw(rectangle(6, 7, 5, 4)).draw(rectangle(13, 13, 5, 4))
            .line(8.5, 11, 8.5, 15, 13, 15)),
    SAVE_TEMPLATE(p -> p.draw(rectangle(3, 8, 18, 12)).line(12, 2.5, 12, 14.5).line(8.5, 11, 12, 14.5, 15.5, 11)),
    IMAGE(p -> p.draw(round(3, 4, 18, 16, 2)).draw(circle(8.5, 9, 1.8))
            .line(3.5, 18, 9.5, 12.5, 13, 16, 16, 13, 20.5, 17)),
    JAVA(p -> p.line(8, 7, 3, 12, 8, 17).line(16, 7, 21, 12, 16, 17).line(13.5, 5, 10.5, 19)),
    PRINT(p -> p.draw(rectangle(7, 3, 10, 5)).draw(round(3, 8, 18, 9, 2))
            .fill(rectangle(7, 14, 10, 7), color(0xFFFFFF))
            .draw(rectangle(7, 14, 10, 7))),
    EXIT(p -> p.line(13, 4, 4, 4, 4, 20, 13, 20).line(9, 12, 20.5, 12).line(16, 7.5, 20.5, 12, 16, 16.5)),
    RENAME(p -> p.line(12, 4, 12, 20).line(9.5, 4, 14.5, 4).line(9.5, 20, 14.5, 20).line(9, 8, 3, 8, 3, 16, 9, 16)
            .line(15, 8, 21, 8, 21, 16, 15, 16)),
    AUTHOR(p -> p.draw(circle(12, 8, 4)).draw(new Arc2D.Double(4, 14, 16, 14, 0, 180, Arc2D.OPEN))
            .line(4, 21, 20, 21)),
    FOLDER(p -> p.draw(folder())),
    DESCRIPTION(p -> p.draw(page()).line(8, 11, 16, 11).line(8, 14, 16, 14).line(8, 17, 13, 17)),
    DELETE(p -> p.line(4, 7, 20, 7).line(9, 7, 9, 4, 15, 4, 15, 7).line(6, 7, 7, 20.5, 17, 20.5, 18, 7)
            .line(10, 11, 10, 17).line(14, 11, 14, 17)),
    UNDO(p -> p.line(8.5, 4, 4, 8.5, 8.5, 13).line(4, 8.5, 15, 8.5)
            .draw(new Arc2D.Double(9.5, 8.5, 11, 11, -90, 180, Arc2D.OPEN))
            .line(15, 19.5, 9, 19.5)),
    REDO(p -> p.line(15.5, 4, 20, 8.5, 15.5, 13).line(20, 8.5, 9, 8.5)
            .draw(new Arc2D.Double(3.5, 8.5, 11, 11, 90, 180, Arc2D.OPEN))
            .line(9, 19.5, 15, 19.5)),
    CUT(p -> p.draw(circle(6.5, 17.5, 3)).draw(circle(17.5, 17.5, 3)).line(8, 15, 17, 3).line(16, 15, 7, 3)),
    COPY(p -> p.draw(round(8, 8, 12, 13, 2)).line(16, 5, 16, 3, 4, 3, 4, 16, 5.5, 16)),
    PASTE(p -> p.draw(round(4, 5, 16, 16, 2)).fill(rectangle(8.5, 3, 7, 4), color(0xFFFFFF))
            .draw(rectangle(8.5, 3, 7, 4)).line(8, 12, 16, 12).line(8, 16, 13, 16)),
    DUPLICATE(p -> p.draw(rectangle(3, 3, 11, 11)).draw(rectangle(10, 10, 11, 11)).line(15.5, 13, 15.5, 18)
            .line(13, 15.5, 18, 15.5)),
    EDIT(p -> p.draw(polygon(4, 20, 5, 15.5, 16, 4.5, 19.5, 8, 8.5, 19)).line(13.5, 7, 17, 10.5)),
    STYLE(p -> p.draw(circle(12, 12, 9)).fill(circle(8, 9.5, 1.6), color(0xDC2626))
            .fill(circle(13, 7.5, 1.6), color(0x059669))
            .fill(circle(16.5, 11.5, 1.6), color(0x2563EB)).fill(circle(9, 15, 1.6), color(0xD97706))),
    SELECT(p -> p.draw(polygon(6, 3, 6, 18.5, 10, 14.8, 12.6, 20.8, 15.2, 19.6, 12.7, 13.8, 18, 13.5))),
    MOVE(p -> p.line(12, 3, 12, 21).line(3, 12, 21, 12).line(9.5, 5.5, 12, 3, 14.5, 5.5)
            .line(9.5, 18.5, 12, 21, 14.5, 18.5)
            .line(5.5, 9.5, 3, 12, 5.5, 14.5).line(18.5, 9.5, 21, 12, 18.5, 14.5)),
    ZOOM(p -> p.magnifier()),
    ZOOM_IN(p -> p.magnifier().line(10, 7, 10, 13).line(7, 10, 13, 10)),
    ZOOM_OUT(p -> p.magnifier().line(7, 10, 13, 10)),
    ZOOM_RESET(p -> p.text("1:1", 10)),
    ZOOM_FIT(p -> p.line(3, 8, 3, 3, 8, 3).line(16, 3, 21, 3, 21, 8).line(21, 16, 21, 21, 16, 21)
            .line(8, 21, 3, 21, 3, 16)
            .draw(rectangle(7.5, 8.5, 9, 7))),
    ROTATE(p -> p.draw(new Arc2D.Double(4, 4, 16, 16, 100, 260, Arc2D.OPEN)).line(8, 1.8, 11.5, 4.2, 9, 7.8)),
    ARRANGE(p -> p.draw(rectangle(8, 3, 8, 5)).draw(rectangle(2.5, 16, 6, 5)).draw(rectangle(9, 16, 6, 5))
            .draw(rectangle(15.5, 16, 6, 5)).line(12, 8, 12, 16).line(5.5, 16, 5.5, 12, 18.5, 12, 18.5, 16)),
    ABOUT(p -> p.draw(circle(12, 12, 9)).line(12, 11, 12, 16.5).fill(circle(12, 7.8, 1.2), IconPen.INK));

    private static final int GRID = 24;

    private final Consumer<IconPen> drawing;

    Icons(Consumer<IconPen> drawing) {
        this.drawing = drawing;
    }

    /** The picture in the given size, for buttons, menus and the tree. */
    public Icon icon(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.translate(x, y);
                boolean enabled = component == null || component.isEnabled();
                if (!enabled) {
                    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
                }
                paint(g, size);
                g.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    /** The picture in the sizes that window managers ask for. */
    public List<Image> images() {
        return IntStream.of(16, 32, 48, 64, 128, 256).<Image>mapToObj(size -> {
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            paint(g, size);
            g.dispose();
            return image;
        }).toList();
    }

    private void paint(Graphics2D g, int size) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.scale(size / (double) GRID, size / (double) GRID);
        drawing.accept(new IconPen(g));
    }

    private static Shape rectangle(double x, double y, double width, double height) {
        return new Rectangle2D.Double(x, y, width, height);
    }

    private static Shape round(double x, double y, double width, double height, double corner) {
        return new RoundRectangle2D.Double(x, y, width, height, corner * 2, corner * 2);
    }

    private static Shape circle(double x, double y, double radius) {
        return new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2);
    }

    private static Shape polygon(double... points) {
        Path2D path = IconPen.path(points);
        path.closePath();
        return path;
    }

    private static Shape folder() {
        return polygon(3, 5, 9, 5, 11, 7.5, 21, 7.5, 21, 19.5, 3, 19.5);
    }

    private static Shape page() {
        return polygon(5, 3, 15, 3, 19, 7, 19, 21, 5, 21);
    }

    private static Shape diamond() {
        return polygon(3, 21, 4.5, 15, 10.5, 13.5, 9, 19.5);
    }

    private static Color color(int rgb) {
        return new Color(rgb);
    }
}
