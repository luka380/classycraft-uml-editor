package io.github.luka380.classycraft.export;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.UmlClass;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.Printable;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PictureTest {

    private static final int RED = 0xFFCC1122;

    @TempDir
    private Path folder;

    private static Diagram redAndPlain() {
        UmlClass red = at(umlClass("Red"), 500, 400);
        red.setStyle(new ElementStyle(0, RED & 0xFFFFFF, 1, "SansSerif", 13));
        UmlClass plain = at(umlClass("Plain"), 700, 700);
        return diagram("d", red, plain, generalization(red, plain));
    }

    private static int count(BufferedImage image, int color, int left, int top, int right, int bottom) {
        int count = 0;
        for (int y = Math.max(0, top); y < Math.min(bottom, image.getHeight()); y++) {
            for (int x = Math.max(0, left); x < Math.min(right, image.getWidth()); x++) {
                if (image.getRGB(x, y) == color) {
                    count++;
                }
            }
        }
        return count;
    }

    @ParameterizedTest
    @ValueSource(strings = {"d.png", "d.jpg", "d.JPEG", "d.gif"})
    void aPictureShowsTheWholeDiagramAndNoEmptySpaceAround(String name) throws IOException {
        Path file = folder.resolve(name);
        new ImageExporter().export(redAndPlain(), file);
        BufferedImage image = ImageIO.read(file.toFile());
        assertTrue(image.getWidth() > 500 && image.getWidth() < 1200, "width " + image.getWidth());
        // The other two formats do not keep every colour exactly.
        if (name.endsWith(".png")) {
            assertTrue(count(image, RED, 0, 0, image.getWidth(), image.getHeight()) > 1000);
        }
    }

    @Test
    void anUnknownEndingIsRefused() {
        assertThrows(IOException.class, () -> new ImageExporter().export(redAndPlain(), folder.resolve("d.bmp")));
        assertFalse(Files.exists(folder.resolve("d.bmp")));
    }

    @Test
    void aHugeDiagramStillFitsIntoMemory() {
        BufferedImage image = new ImageExporter().render(
                diagram("d", at(umlClass("A"), 0, 0), at(umlClass("B"), 20_000, 20_000)));
        assertTrue((long) image.getWidth() * image.getHeight() < 41_000_000L);
    }

    @Test
    void aPrintedPageContainsTheDiagram() {
        DiagramPage page = new DiagramPage(redAndPlain());
        BufferedImage sheet = new BufferedImage(600, 850, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        PageFormat format = new PageFormat();
        Paper paper = new Paper();
        paper.setSize(600, 850);
        paper.setImageableArea(100, 100, 150, 150);
        format.setPaper(paper);
        assertEquals(Printable.PAGE_EXISTS, page.print(g, format, 0));
        assertEquals(Printable.NO_SUCH_PAGE, page.print(g, format, 1));
        int all = count(sheet, RED, 0, 0, 600, 850);
        assertTrue(all > 50, "the red class is missing");
        assertEquals(all, count(sheet, RED, 100, 100, 250, 250), "the diagram must be made to fit");
        assertFalse(page.isWide());
    }
}
