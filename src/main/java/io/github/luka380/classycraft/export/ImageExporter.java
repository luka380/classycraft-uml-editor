package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.storage.AtomicFile;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;

/** Saves a diagram as a picture. The format follows from the ending of the file name. */
public class ImageExporter {

    /** The picture formats the user can choose from. */
    public enum ImageFormat {
        PNG("png"),
        JPEG("jpg", "jpeg"),
        GIF("gif");

        private final List<String> extensions;

        ImageFormat(String... extensions) {
            this.extensions = List.of(extensions);
        }

        public List<String> getExtensions() {
            return extensions;
        }

        static ImageFormat of(Path file) throws IOException {
            String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
            return Arrays.stream(values()).filter(f -> f.extensions.stream().anyMatch(e -> name.endsWith("." + e)))
                    .findFirst().orElseThrow(() -> new IOException(
                            "The file name must end with .png, .jpg, .jpeg or .gif."));
        }
    }

    private static final int MARGIN = 20;
    private static final double SCALE = 2;
    private static final double MAX_PIXELS = 40_000_000;

    public void export(Diagram diagram, Path file) throws IOException {
        ImageFormat format = ImageFormat.of(file);
        ByteArrayOutputStream content = new ByteArrayOutputStream();
        if (!ImageIO.write(render(diagram), format.name(), content)) {
            throw new IOException("This Java cannot write " + format + " pictures.");
        }
        AtomicFile.write(file, content.toByteArray());
    }

    /** Twice the normal size for sharp text, less for a diagram that would not fit into memory. */
    BufferedImage render(Diagram diagram) {
        DiagramScene scene = new DiagramScene(diagram);
        Rectangle2D page = scene.getPageBounds();
        double width = page.getWidth() + 2 * MARGIN;
        double height = page.getHeight() + 2 * MARGIN;
        double scale = Math.min(SCALE, Math.sqrt(MAX_PIXELS / (width * height)));
        BufferedImage image = new BufferedImage(Math.max(1, (int) Math.ceil(width * scale)),
                Math.max(1, (int) Math.ceil(height * scale)), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        g.scale(scale, scale);
        g.translate(MARGIN - page.getX(), MARGIN - page.getY());
        scene.paintPage(g);
        g.dispose();
        return image;
    }
}
