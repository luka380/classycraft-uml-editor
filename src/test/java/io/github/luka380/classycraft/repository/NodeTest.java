package io.github.luka380.classycraft.repository;

import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.NodeEvent.Type;
import io.github.luka380.classycraft.repository.element.UmlClass;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class NodeTest {

    @Test
    void theTreeOnlyAcceptsChildrenThatMakeSense() {
        Project project = project("P");
        assertThrows(ValidationException.class, () -> project.addChild(new Diagram("d")));
        assertThrows(ValidationException.class, () -> project.addChild(umlClass("A")));
        assertThrows(ValidationException.class, () -> new PackageNode("p").addChild(umlClass("A")));
        assertThrows(ValidationException.class, () -> new Diagram("d").addChild(new PackageNode("p")));
        assertThrows(ValidationException.class, () -> new ProjectExplorer().addChild(new PackageNode("p")));
        assertTrue(project.getChildren().isEmpty());
    }

    @Test
    void siblingsCannotShareAName() {
        PackageNode orders = pack("orders");
        Project project = project("P", orders, pack("other"));
        assertThrows(ValidationException.class, () -> project.addChild(pack("orders")));
        assertThrows(ValidationException.class, () -> orders.requireFreeName("other"));
        assertEquals("orders", orders.requireFreeName(" orders "), "a node may keep its own name");
        assertEquals("orders2", project.findFreeName("orders"));
        assertEquals("free", project.findFreeName("free"));
        assertEquals("Order2", project.findFreeName("Order3", Set.of("order3")),
                "capital letters make no difference");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "a\nb", "a\u0000b"})
    void badNamesAreRefused(String name) {
        assertThrows(ValidationException.class, () -> new Project(name, "me"));
        assertThrows(ValidationException.class, () -> new PackageNode("p").setName(name));
    }

    /** Whatever the user can enter, a file can hold. */
    @Test
    void lineBreaksCountAsLetters() {
        assertThrows(ValidationException.class, () -> new Diagram("d").setDescription("a" + "\n".repeat(12_000) + "b"));
        String longest = "a\n".repeat(999) + "ab";
        Diagram diagram = new Diagram("d");
        diagram.setDescription(longest);
        assertEquals(longest, diagram.getDescription());
    }

    @Test
    void namesHaveALimit() {
        assertEquals(100, new Diagram("x".repeat(100)).getName().length());
        assertThrows(ValidationException.class, () -> new Diagram("x".repeat(101)));
    }

    @Test
    void packagesCannotBeNestedForever() {
        ClassyNodeComposite place = project("P");
        for (int i = 0; i < Limits.PACKAGE_DEPTH; i++) {
            PackageNode inner = pack("p");
            place.addChild(inner);
            place = inner;
        }
        ClassyNodeComposite deepest = place;
        assertThrows(ValidationException.class, () -> deepest.addChild(pack("p")));
    }

    @Test
    void eventsReachEveryNodeAbove() {
        UmlClass order = umlClass("Order");
        Diagram diagram = diagram("d");
        Project project = project("P", pack("p", diagram));
        List<NodeEvent> events = new ArrayList<>();
        project.addSubscriber(events::add);

        diagram.addChild(order);
        order.setName("Bill");
        diagram.removeChild(order);
        order.setName("Silent");

        assertEquals(List.of(new NodeEvent(Type.CHILD_ADDED, diagram, order),
                new NodeEvent(Type.CHANGED, order, null),
                new NodeEvent(Type.CHILD_REMOVED, diagram, order)), events);
    }

    @Test
    void nodesKnowTheirPlace() {
        UmlClass order = umlClass("Order");
        PackageNode inner = pack("inner", diagram("d", order));
        Project project = project("P", pack("p", inner));
        assertSame(project, order.getProject().orElseThrow());
        assertSame(inner, order.getDiagram().getParent());
        inner.getParent().removeChild(inner);
        assertNull(inner.getParent());
        assertTrue(order.getProject().isEmpty());
    }

    @Test
    void aProjectKnowsWhetherItDiffersFromItsFile() {
        Project project = project("P");
        assertTrue(project.isChanged(), "a new project has no file yet");
        project.setState(1);
        project.markSaved(Path.of("/tmp/p.classyp"), "");
        assertFalse(project.isChanged());
        project.setState(0);
        assertTrue(project.isChanged());
        project.setState(1);
        assertFalse(project.isChanged());
        assertEquals(Path.of("/tmp"), project.getFolder().orElseThrow());
    }
}
