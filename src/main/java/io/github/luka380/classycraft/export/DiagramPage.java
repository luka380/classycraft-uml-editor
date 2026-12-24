package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;

/** A diagram on one sheet of paper. It is made smaller if it does not fit, but never larger. */
public class DiagramPage implements Printable {

    private final DiagramScene scene;

    public DiagramPage(Diagram diagram) {
        scene = new DiagramScene(diagram);
    }

    /** Whether the sheet should lie on its long side. */
    public boolean isWide() {
        Rectangle2D page = scene.getPageBounds();
        return page.getWidth() > page.getHeight();
    }

    @Override
    public int print(Graphics graphics, PageFormat format, int pageIndex) {
        if (pageIndex > 0) {
            return NO_SUCH_PAGE;
        }
        Rectangle2D page = scene.getPageBounds();
        double scale = Math.min(1, Math.min(format.getImageableWidth() / page.getWidth(),
                format.getImageableHeight() / page.getHeight()));
        Graphics2D g = (Graphics2D) graphics.create();
        g.translate(format.getImageableX(), format.getImageableY());
        g.scale(scale, scale);
        g.translate(-page.getX(), -page.getY());
        scene.paintPage(g);
        g.dispose();
        return PAGE_EXISTS;
    }
}
