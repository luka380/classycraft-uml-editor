package io.github.luka380.classycraft.repository;

import static io.github.luka380.classycraft.Uml.abstractClass;
import static io.github.luka380.classycraft.Uml.association;
import static io.github.luka380.classycraft.Uml.connect;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.umlClass;
import static io.github.luka380.classycraft.Uml.umlEnum;
import static io.github.luka380.classycraft.Uml.umlInterface;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.element.UmlClass;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ElementTest {

    private static void refused(Runnable action) {
        assertThrows(ValidationException.class, action::run);
    }

    @ParameterizedTest
    @ValueSource(strings = {"int", "String", "double[][]", "List<String>", "Map<String, List<int[]>>",
        "Set<? extends Order>", "Comparator<? super T>", "java.util.Date", "Class<?>"})
    void typesKeepTheirText(String text) {
        assertEquals(text, JavaType.parse(text).toString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "List<", "List<int>", "int<String>", "a b", "class", "void", "List<String>>", "[]",
        "?", "1st", "Map<String,>", "a..b", "var"})
    void badTypesAreRefused(String text) {
        refused(() -> JavaType.parse(text));
    }

    @Test
    void aClassCannotHaveTheSameMemberTwice() {
        refused(() -> umlClass("A", "-x: int", "+x: String"));
        refused(() -> umlClass("A", "+f(a: int): void", "+f(b: int): int"));
        refused(() -> umlClass("A", "+A(a: int)", "-A(b: int)"));
        refused(() -> umlEnum("E", "ONE", "ONE"));
        assertDoesNotThrow(() -> umlClass("A", "-x: int", "+f(a: int): void", "+f(a: String): void", "+x(): int"));
    }

    @Test
    void onlyAnAbstractClassMayHaveAbstractMethods() {
        refused(() -> umlClass("A", "+f(): void {abstract}"));
        assertDoesNotThrow(() -> abstractClass("A", "+f(): void {abstract}"));
        refused(() -> abstractClass("A", "-f(): void {abstract}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"class", "1A", "A B", "", "A<B>", "record", "int"})
    void classNamesMustBeJavaNames(String name) {
        refused(() -> new UmlClass(name, new Position(0, 0)));
    }

    @Test
    void positionSizeAndRotationStayInRange() {
        assertEquals(new Position(0, 0), new Position(-5, -1));
        assertEquals(new Size(0, Limits.SIZE), new Size(-3, 1_000_000));
        UmlClass box = umlClass("A");
        box.setRotation(450);
        assertEquals(90, box.getRotation());
        box.setRotation(-90);
        assertEquals(270, box.getRotation());
        refused(() -> new ElementStyle(0, 0, 0, "Serif", 12));
        refused(() -> new ElementStyle(0, 0, 1, "Serif", 500));
    }

    @Test
    void copyIsIndependentAndRestoreBringsEverythingBack() {
        UmlClass original = umlClass("Order<T>", "-total: double", "+Order(total: double)", "+pay(): void");
        original.setDescription("An order");
        original.setRotation(90);
        UmlClass before = original.copy();
        original.setMembers(true, List.of(), List.of(), List.of());
        original.setName("Changed");
        original.setTypeParameters(List.of());
        original.setDescription("");
        original.setRotation(0);
        assertEquals("Order", before.getName());
        assertEquals(1, before.getAttributes().size());
        original.restore(before);
        assertEquals("Order", original.getName());
        assertEquals(List.of("T"), original.getTypeParameters());
        assertEquals("An order", original.getDescription());
        assertEquals(90, original.getRotation());
        assertEquals(3, original.getContents().size());
    }

    // ---- which connections are allowed ----

    private final Interclass a = umlClass("A", "-own: int");
    private final Interclass b = umlClass("B");
    private final Interclass c = umlClass("C");
    private final Interclass i = umlInterface("I<T>");
    private final Interclass e = umlEnum("E", "ONE");
    private final Diagram diagram = diagram("d", a, b, c, i, e);

    private void allowed(Connection connection) {
        diagram.requireAllowed(connection, null);
        diagram.addChild(connection);
    }

    private void notAllowed(Connection connection) {
        refused(() -> diagram.requireAllowed(connection, null));
    }

    @Test
    void generalizationFollowsTheRulesOfJava() {
        notAllowed(generalization(a, a));
        notAllowed(generalization(a, e));
        notAllowed(generalization(i, a));
        notAllowed(generalization(e, a));
        allowed(generalization(e, i));
        allowed(generalization(a, b));
        notAllowed(generalization(a, b));
        notAllowed(generalization(a, c));
        allowed(generalization(a, i, "String"));
        allowed(generalization(b, c));
        notAllowed(generalization(c, a));
    }

    @Test
    void typeArgumentsMustFitTheTarget() {
        notAllowed(generalization(b, i, "String", "String"));
        notAllowed(generalization(a, b, "String"));
        allowed(generalization(b, i));
    }

    @Test
    void anAssociationNeedsAnOwnerAndAFreeName() {
        notAllowed(association(ConnectionType.AGGREGATION, i, a, "x", Multiplicity.ONE));
        notAllowed(association(ConnectionType.AGGREGATION, a, b, "own", Multiplicity.ONE));
        allowed(association(ConnectionType.COMPOSITION, a, b, "part", Multiplicity.MANY));
        notAllowed(association(ConnectionType.AGGREGATION, a, c, "part", Multiplicity.ONE));
        allowed(association(ConnectionType.AGGREGATION, a, a, "next", Multiplicity.ONE));
    }

    @Test
    void aDependencyConnectsTwoDifferentElementsOnce() {
        notAllowed(connect(ConnectionType.DEPENDENCY, a, a));
        allowed(connect(ConnectionType.DEPENDENCY, a, b));
        notAllowed(connect(ConnectionType.DEPENDENCY, a, b));
        allowed(connect(ConnectionType.DEPENDENCY, b, a));
    }

    @Test
    void editingABoxCannotBreakItsConnections() {
        allowed(association(ConnectionType.COMPOSITION, a, b, "part", Multiplicity.MANY));
        allowed(generalization(b, i, "String"));
        Interclass withPart = umlClass("A", "-part: int");
        refused(() -> diagram.requireAllowedEdit(a, withPart));
        Interclass notGeneric = umlInterface("I");
        refused(() -> diagram.requireAllowedEdit(i, notGeneric));
        assertDoesNotThrow(() -> diagram.requireAllowedEdit(a, umlClass("Renamed")));
    }

    @Test
    void theTextOfAConnectionFollowsItsEnds() {
        Connection connection = generalization(a, b);
        assertTrue(connection.getDisplayName().contains("A") && connection.getDisplayName().contains("B"));
        b.setName("Base");
        assertTrue(connection.getDisplayName().contains("Base"));
    }
}
