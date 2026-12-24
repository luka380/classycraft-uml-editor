package io.github.luka380.classycraft.controller;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.connect;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static io.github.luka380.classycraft.Uml.umlEnum;
import static io.github.luka380.classycraft.Uml.umlInterface;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.TestApp;
import io.github.luka380.classycraft.export.JavaCodeGenerator;
import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.UmlClass;
import java.awt.geom.Rectangle2D;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class DiagramControllerTest {

    @TempDir
    private Path home;
    private TestApp app;
    private final Interclass order = at(umlClass("Order"), 10, 10);
    private final Interclass item = at(umlClass("Item"), 300, 50);
    private final Interclass box = at(umlInterface("Box<T>"), 600, 300);
    private final Interclass state = at(umlEnum("State", "NEW"), 100, 400);
    private final Diagram diagram = diagram("Main", order, item, box, state);
    private final PackageNode shop = pack("shop", diagram);

    @BeforeEach
    void start() {
        app = new TestApp(home).with(project("P", shop));
    }

    private Rectangle2D area(Interclass box) {
        return new DiagramScene(diagram).painterOf(box).getShape().getBounds2D();
    }

    @Test
    void aNameThatIsTakenKeepsTheDialogOpen() {
        app.dialogs.edit((Interclass i) -> i.setName("Order")).edit((Interclass i) -> i.setName("Bill"));
        Interclass added = app.diagrams.insert(diagram, InterclassType.CLASS, new Position(7, 8)).orElseThrow();
        assertEquals("Bill", added.getName());
        assertEquals(new Position(7, 8), added.getPosition());
        assertEquals(1, app.dialogs.refusals.size());
        app.dialogs.answer(FakeDialogs.CANCEL);
        assertTrue(app.diagrams.insert(diagram, InterclassType.ENUM, new Position(0, 0)).isEmpty());
        assertEquals(5, diagram.getElements().size());
    }

    @Test
    void connectingAsksOnlyForWhatItNeeds() {
        assertTrue(app.diagrams.connect(diagram, ConnectionType.GENERALIZATION, order, item).isPresent());
        assertEquals(List.of(), app.dialogs.questions);
        app.dialogs.edit((Connection c) -> c.setTypeArguments(List.of(JavaType.of("String"))));
        assertTrue(app.diagrams.connect(diagram, ConnectionType.GENERALIZATION, item, box).isPresent());
        app.dialogs.edit((Connection c) -> { }).edit((Connection c) -> { });
        app.diagrams.connect(diagram, ConnectionType.AGGREGATION, order, item);
        Association second = (Association)
                app.diagrams.connect(diagram, ConnectionType.AGGREGATION, order, item).orElseThrow();
        assertEquals("item2", second.getAttributeName(), "a free name is suggested");
    }

    @Test
    void aForbiddenConnectionIsExplained() {
        assertTrue(app.diagrams.connect(diagram, ConnectionType.GENERALIZATION, order, state).isEmpty());
        assertTrue(app.diagrams.connect(diagram, ConnectionType.COMPOSITION, box, order).isEmpty());
        assertEquals(2, app.takeProblems().size());
        assertFalse(app.commands.canUndo());
    }

    @Test
    void copiesAreIndependentAndKeepTheirConnections() {
        Connection line = generalization(order, item);
        diagram.addChild(line);
        List<DiagramElement> copies = app.diagrams.duplicate(diagram, List.of(order, item));
        assertEquals(3, copies.size());
        Connection copy = (Connection) copies.getLast();
        assertNotSame(line, copy);
        assertSame(copies.get(0), copy.getFrom());
        assertEquals("Order2", copy.getFrom().getName());
        assertEquals(new Position(40, 40), copy.getFrom().getPosition());
        assertTrue(app.diagrams.duplicate(diagram, List.of(line)).isEmpty(), "a line alone cannot be duplicated");
        assertEquals(1, app.takeProblems().size());
    }

    @Test
    void copiesOfNamesThatDifferOnlyInCapitals() {
        diagram.addChild(umlClass("Tag1"));
        diagram.addChild(umlClass("tag2"));
        List<DiagramElement> originals = diagram.getElements().subList(4, 6);
        assertEquals(List.of("Tag3", "tag4"), app.diagrams.duplicate(diagram, originals).stream()
                .map(DiagramElement::getName).toList());
        assertEquals(List.of(), app.takeProblems());
    }

    @Test
    void theClipboardWorksBetweenDiagrams() {
        Diagram other = diagram("Other");
        shop.addChild(other);
        assertFalse(app.diagrams.canPaste());
        app.diagrams.copy(diagram, List.of(order));
        app.projects.rename(order, "Changed");
        assertEquals("Order", app.diagrams.paste(other).getFirst().getName(), "the copy was made earlier");
        Interclass second = (Interclass) app.diagrams.paste(other).getFirst();
        assertEquals("Order2", second.getName());
        assertEquals(new Position(70, 70), second.getPosition());
        app.diagrams.cut(diagram, List.of(item));
        assertFalse(diagram.getElements().contains(item));
        assertEquals(item.getPosition(), ((Interclass) app.diagrams.paste(other).getFirst()).getPosition());
    }

    @Test
    void aNewClassNameReachesEveryTypeThatMeansTheClass() throws Exception {
        Interclass bill = umlClass("Bill<Item>", "-other: Item", "-items: Order[]", "+Bill(o: Order)",
                "+add(o: Map<String, ? extends Order>): shop.main.Order");
        diagram.addChild(bill);
        diagram.addChild(umlInterface("Seller", "+sell(o: Order): Seller"));
        Connection boxOfOrders = connect(ConnectionType.DEPENDENCY, item, box);
        boxOfOrders.setTypeArguments(List.of(JavaType.of("Order")));
        diagram.addChild(boxOfOrders);
        shop.addChild(diagram("Own", umlClass("Order"), umlClass("User", "-x: Order", "-y: shop.main.Order")));
        shop.addChild(diagram("Taken", umlClass("Sale"), umlClass("User", "-x: List<shop.main.Order>")));
        String before = app.snapshot();

        app.projects.rename(order, "Sale");
        String after = app.snapshot();
        assertEquals(List.of(), app.takeProblems());
        assertEquals("[- other: Item, - items: Sale[]]", ((UmlClass) bill).getAttributes().toString());
        assertEquals("[+ «create» (o: Sale)]", ((UmlClass) bill).getConstructors().toString());
        assertEquals("[+ add(o: Map<String, ? extends Sale>): shop.main.Sale]",
                ((UmlClass) bill).getMethods().toString());
        assertEquals("[Sale]", boxOfOrders.getTypeArguments().toString());
        assertEquals("[- x: Order, - y: shop.main.Sale]", attributesOfUserIn("Own"));
        assertEquals("[- x: List<shop.main.Sale>]", attributesOfUserIn("Taken"));
        new JavaCodeGenerator().generate(diagram.getProject().orElseThrow());

        app.commands.undo();
        assertEquals(before, app.snapshot());
        app.commands.redo();
        assertEquals(after, app.snapshot());

        app.dialogs.edit((Interclass copy) -> copy.setName("Bill2"));
        app.diagrams.edit(bill);
        app.dialogs.edit((Interclass copy) -> copy.setName("Trade"));
        app.diagrams.edit(order);
        assertEquals("[- other: Item, - items: Trade[]]", ((UmlClass) bill).getAttributes().toString());
    }

    /** Without the package, the name would mean the class of the same diagram. */
    @Test
    void aNewClassNameIsWrittenInFullWhereItIsTaken() {
        shop.addChild(diagram("Other", umlClass("Sale"), umlClass("User", "-x: Order")));
        app.projects.rename(order, "Sale");
        assertEquals("[- x: shop.main.Sale]", attributesOfUserIn("Other"));
    }

    /** The class gets a name that a well-known class of Java has, and loses it again. */
    @Test
    void aRenameLeavesTheClassesOfJavaAlone() {
        shop.addChild(diagram("Other", umlClass("User", "-x: String", "-y: List<Order>", "-z: List<String>")));
        diagram.addChild(umlClass("Bill<String>", "-a: String", "-b: Order"));
        app.projects.rename(order, "String");
        assertEquals("[- x: java.lang.String, - y: List<String>, - z: List<java.lang.String>]",
                attributesOfUserIn("Other"));
        assertEquals("[- a: String, - b: shop.main.String]", attributesOfUserIn("Main"));
        app.projects.rename(order, "Text");
        assertEquals("[- x: java.lang.String, - y: List<Text>, - z: List<java.lang.String>]",
                attributesOfUserIn("Other"));
        assertEquals("[- a: String, - b: Text]", attributesOfUserIn("Main").replace("shop.main.", ""));
        app.commands.undo();
        app.commands.undo();
        assertEquals("[- x: String, - y: List<Order>, - z: List<String>]", attributesOfUserIn("Other"));
    }

    @Test
    void aRenameLeavesOtherClassesWithTheNewNameAlone() {
        shop.addChild(diagram("Sales", umlClass("Sale")));
        shop.addChild(diagram("Other", umlClass("User", "-x: Sale", "-y: Order")));
        app.projects.rename(order, "Sale");
        assertEquals("[- x: shop.sales.Sale, - y: shop.main.Sale]", attributesOfUserIn("Other"));
    }

    private String attributesOfUserIn(String name) {
        Diagram place = shop.getDiagrams().stream().filter(d -> d.getName().equals(name)).findFirst().orElseThrow();
        return ((UmlClass) place.getInterclasses().getLast()).getAttributes().toString();
    }

    @Test
    void aligning() {
        List<Interclass> all = List.of(order, item, box);
        app.diagrams.align(diagram, all, Alignment.RIGHT);
        assertEquals(area(order).getMaxX(), area(box).getMaxX(), 1);
        assertEquals(area(item).getMaxX(), area(box).getMaxX(), 1);
        app.commands.undo();
        app.diagrams.align(diagram, all, Alignment.MIDDLE);
        assertEquals(area(order).getCenterY(), area(box).getCenterY(), 1);
        app.commands.undo();
        app.diagrams.distribute(diagram, all, true);
        assertEquals(area(item).getX() - area(order).getMaxX(), area(box).getX() - area(item).getMaxX(), 1.5);
    }

    @Test
    void arrangingPutsParentsAboveChildrenWithoutOverlap() {
        diagram.addChild(generalization(order, item));
        diagram.addChild(generalization(item, box));
        List<Interclass> all = diagram.getInterclasses();
        all.forEach(i -> i.setPosition(new Position(50, 50)));
        app.diagrams.arrange(diagram);
        assertTrue(area(box).getMaxY() < area(item).getY());
        assertTrue(area(item).getMaxY() < area(order).getY());
        for (Interclass one : all) {
            for (Interclass two : all) {
                assertTrue(one == two || !area(one).intersects(area(two)), one.getName() + " covers " + two.getName());
            }
        }
    }

    @Test
    void theExplorerItselfCannotBeRenamedOrRemoved() {
        app.projects.rename(app.explorer);
        app.projects.remove(app.explorer);
        assertEquals(List.of("The project explorer cannot be renamed.", "The project explorer cannot be deleted."),
                app.takeProblems());
    }

    @Test
    void aBadNameInTheTreeIsExplained() {
        app.projects.rename(order, "not a name");
        app.projects.rename(order, "Item");
        assertEquals(2, app.takeProblems().size());
        assertEquals("Order", order.getName());
    }
}
