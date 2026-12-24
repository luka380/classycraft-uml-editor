package io.github.luka380.classycraft.painter;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.association;
import static io.github.luka380.classycraft.Uml.connect;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.umlClass;
import static io.github.luka380.classycraft.Uml.umlInterface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.RandomModels;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import org.junit.jupiter.api.Test;

class DiagramSceneTest {

    private final Interclass left = at(umlClass("Left", "-value: String"), 100, 100);
    private final Interclass right = at(umlClass("Right"), 500, 100);
    private final Connection line = generalization(left, right);
    private final Diagram diagram = diagram("d", left, right, line);
    private final DiagramScene scene = new DiagramScene(diagram);

    private Rectangle2D area(Interclass box) {
        return scene.painterOf(box).getShape().getBounds2D();
    }

    private static Point2D center(Rectangle2D area) {
        return new Point2D.Double(area.getCenterX(), area.getCenterY());
    }

    @Test
    void elementsAreFoundWhereTheyAreDrawn() {
        assertSame(left, scene.elementAt(center(area(left))).orElseThrow());
        assertSame(line, scene.elementAt(center(scene.painterOf(line).getShape().getBounds2D())).orElseThrow());
        assertTrue(scene.interclassAt(center(scene.painterOf(line).getShape().getBounds2D())).isEmpty());
        assertTrue(scene.elementAt(new Point2D.Double(5, 5)).isEmpty());
        assertEquals(List.of(left), List.copyOf(scene.elementsIn(new Rectangle2D.Double(90, 90, 20, 20))));
        assertEquals(3, scene.elementsIn(new Rectangle2D.Double(0, 0, 900, 900)).size());
    }

    @Test
    void theBoxOnTopWins() {
        Interclass top = at(umlClass("Top"), 100, 100);
        diagram.addChild(top);
        assertSame(top, scene.elementAt(new Point2D.Double(110, 110)).orElseThrow());
    }

    @Test
    void aConnectionFollowsItsEndsAndStopsAtTheirBorders() {
        Rectangle2D before = scene.painterOf(line).getShape().getBounds2D();
        assertTrue(before.getX() >= area(left).getMaxX() - 1 && before.getMaxX() <= area(right).getX() + 1);
        right.setPosition(new Position(500, 600));
        scene.invalidate(right);
        assertNotEquals(before, scene.painterOf(line).getShape().getBounds2D());
        assertSame(line, scene.elementAt(center(scene.painterOf(line).getShape().getBounds2D())).orElseThrow());
    }

    @Test
    void aBoxIsAsLargeAsItsTextNeeds() {
        double before = area(left).getWidth();
        left.setName("AnExtremelyLongNameForAClassThatNeedsSpace");
        scene.invalidate(left);
        assertTrue(area(left).getWidth() > before);
        left.setSize(new Size(900, 5));
        scene.invalidate(left);
        assertEquals(900, area(left).getWidth(), 1);
        assertTrue(area(left).getHeight() > 30, "the text must still fit");
    }

    @Test
    void rotationKeepsTheCentre() {
        left.setSize(new Size(300, 100));
        scene.invalidate(left);
        Rectangle2D before = area(left);
        left.setRotation(90);
        scene.invalidate(left);
        Rectangle2D after = area(left);
        assertEquals(before.getCenterX(), after.getCenterX(), 1);
        assertEquals(before.getWidth(), after.getHeight(), 1);
        assertEquals(before.getHeight(), after.getWidth(), 1);
        assertTrue(scene.elementAt(new Point2D.Double(before.getX() + 2, before.getY() + 2)).isEmpty());
    }

    @Test
    void connectionsBetweenTheSameBoxesDoNotCoverEachOther() {
        Connection second = association(ConnectionType.AGGREGATION, left, right, "other", Multiplicity.ONE);
        Connection third = connect(ConnectionType.DEPENDENCY, right, left);
        diagram.addChild(second);
        diagram.addChild(third);
        List<Double> heights = List.of(line, second, third).stream()
                .map(c -> scene.painterOf(c).getShape().getBounds2D().getCenterY()).sorted().toList();
        assertTrue(heights.get(1) - heights.get(0) > 5 && heights.get(2) - heights.get(1) > 5, heights.toString());
    }

    @Test
    void aConnectionToItselfIsVisible() {
        Connection loop = association(ConnectionType.AGGREGATION, left, left, "next", Multiplicity.ONE);
        diagram.addChild(loop);
        Rectangle2D area = scene.painterOf(loop).getPaintedBounds();
        assertTrue(area.getWidth() > 20 && area.getHeight() > 20);
    }

    @Test
    void anEmptyDiagramCanBeShown() {
        DiagramScene empty = new DiagramScene(diagram("empty"));
        assertTrue(empty.elementAt(new Point2D.Double(1, 1)).isEmpty());
        assertFalse(empty.getBounds().getWidth() < 0);
    }

    @Test
    void everythingThatCanExistCanBePainted() {
        for (int seed = 0; seed < 60; seed++) {
            RandomModels random = new RandomModels(seed);
            Diagram any = random.diagram("d");
            any.addChild(umlInterface("Extra", "+f(): void"));
            DiagramScene anyScene = new DiagramScene(any);
            BufferedImage image = new BufferedImage(1000, 1000, BufferedImage.TYPE_INT_RGB);
            var g = image.createGraphics();
            anyScene.paint(g);
            any.getElements().forEach(e -> anyScene.painterOf(e).paintSelection(g));
            Rectangle2D bounds = anyScene.getBounds();
            any.getElements().forEach(e -> assertTrue(bounds.contains(anyScene.painterOf(e).getPaintedBounds())));
            g.dispose();
        }
    }
}
