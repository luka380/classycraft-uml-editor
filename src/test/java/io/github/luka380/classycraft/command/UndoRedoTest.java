package io.github.luka380.classycraft.command;

import static io.github.luka380.classycraft.Uml.at;
import static io.github.luka380.classycraft.Uml.association;
import static io.github.luka380.classycraft.Uml.diagram;
import static io.github.luka380.classycraft.Uml.generalization;
import static io.github.luka380.classycraft.Uml.pack;
import static io.github.luka380.classycraft.Uml.project;
import static io.github.luka380.classycraft.Uml.umlClass;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.RandomModels;
import io.github.luka380.classycraft.TestApp;
import io.github.luka380.classycraft.controller.Alignment;
import io.github.luka380.classycraft.controller.DiagramController;
import io.github.luka380.classycraft.controller.Dialogs.DiagramDetails;
import io.github.luka380.classycraft.controller.Dialogs.ProjectDetails;
import io.github.luka380.classycraft.controller.FakeDialogs;
import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.DiagramElement;
import io.github.luka380.classycraft.repository.element.ElementStyle;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Position;
import io.github.luka380.classycraft.repository.element.Size;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.LongStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class UndoRedoTest {

    @TempDir
    private Path home;
    private TestApp app;
    private final UmlClass order = at(umlClass("Order", "-total: double"), 10, 20);
    private final UmlClass item = at(umlClass("Item"), 300, 40);
    private final UmlClass base = at(umlClass("Base"), 150, 300);
    private final Connection items = association(ConnectionType.COMPOSITION, order, item, "items", Multiplicity.MANY);
    private final Connection parent = generalization(order, base);
    private final Diagram diagram = diagram("Main", order, item, base, items, parent);
    private final PackageNode shop = pack("shop", diagram);
    private final Project project = project("Web shop", shop);

    @BeforeEach
    void start() {
        app = new TestApp(home).with(project);
        project.markSaved(home.resolve("shop.classyp"), "");
    }

    /** Runs a change and checks that undo and redo lead exactly to the states before and after it. */
    private void check(Runnable change) {
        String before = app.snapshot();
        change.run();
        assertEquals(List.of(), app.takeProblems());
        String after = app.snapshot();
        assertNotEquals(before, after, "the change did nothing");
        for (int i = 0; i < 2; i++) {
            app.commands.undo();
            assertEquals(before, app.snapshot());
            app.commands.redo();
            assertEquals(after, app.snapshot());
        }
    }

    @Test
    void nodesOfTheTree() {
        app.dialogs.answer(new ProjectDetails("Second", "Me", home));
        check(() -> app.projects.newProject());
        app.dialogs.answer("billing");
        check(() -> app.projects.addPackage(project));
        app.dialogs.answer(new DiagramDetails("Extra", null));
        check(() -> app.projects.addDiagram(shop));
        app.dialogs.answer(new DiagramDetails("Pattern", new Template("Observer", null)));
        check(() -> app.projects.addDiagram(shop));
        check(() -> app.projects.rename(shop, "store"));
        check(() -> app.projects.rename(order, "Bill"));
        app.dialogs.answer("Someone else");
        check(() -> app.projects.editAuthor(project));
        app.dialogs.answer("What this shows");
        check(() -> app.projects.editDescription(diagram));
        check(() -> app.projects.remove(order));
        check(() -> app.projects.remove(diagram));
        check(() -> app.projects.remove(shop));
        check(() -> app.projects.remove(project));
        app.undoAll();
        assertFalse(project.isChanged());
        assertEquals(List.of(order, item, base, items, parent), diagram.getElements());
    }

    @Test
    void elementsOfADiagram() {
        app.dialogs.edit((Interclass box) -> box.setName("New"));
        check(() -> app.diagrams.insert(diagram, InterclassType.INTERFACE, new Position(5, 5)));
        app.dialogs.edit((Connection c) -> c.setName("knows"));
        check(() -> app.diagrams.connect(diagram, ConnectionType.AGGREGATION, item, base));
        check(() -> app.diagrams.connect(diagram, ConnectionType.DEPENDENCY, item, base));
        check(() -> app.diagrams.duplicate(diagram, List.of(order, item)));
        app.diagrams.copy(diagram, List.of(order, base));
        check(() -> app.diagrams.paste(diagram));
        check(() -> app.diagrams.cut(diagram, List.of(base)));
        check(() -> app.diagrams.paste(diagram));
        check(() -> app.diagrams.resize(order, new Size(400, 300)));
        check(() -> app.diagrams.resetSize(diagram, List.of(order)));
        check(() -> app.diagrams.rotate(diagram, List.of(order, item), 90));
        app.dialogs.answer(new ElementStyle(0xAA0000, 0xFFEEDD, 3, "Serif", 20));
        check(() -> app.diagrams.editStyle(diagram, List.of(order, items)));
        check(() -> app.diagrams.align(diagram, List.of(order, item), Alignment.LEFT));
        check(() -> app.diagrams.arrange(diagram));
        check(() -> app.diagrams.delete(diagram, List.of(order)));
    }

    @Test
    void distributing() {
        check(() -> app.diagrams.distribute(diagram, List.of(order, item, base), true));
        check(() -> app.diagrams.distribute(diagram, List.of(order, item, base), false));
    }

    /** In the first version, connections kept pointing at an edited copy after undo. */
    @Test
    void connectionsStayWithTheirElements() {
        app.dialogs.edit((Interclass box) -> box.setName("Purchase"));
        check(() -> app.diagrams.edit(order));
        assertSame(order, items.getFrom());
        assertEquals("Purchase", items.getFrom().getName());
        app.commands.undo();
        assertEquals("Order", items.getFrom().getName());
        assertTrue(diagram.getElements().contains(items.getFrom()));

        app.diagrams.delete(diagram, List.of(order));
        assertEquals(List.of(item, base), diagram.getElements(), "connections go with their element");
        app.commands.undo();
        assertEquals(List.of(order, item, base, items, parent), diagram.getElements());
        assertSame(order, items.getFrom());
    }

    @Test
    void aConnectionCanChangeItsTypeAndItsEnds() {
        app.dialogs.answer(association(ConnectionType.AGGREGATION, order, item, "things", Multiplicity.ONE));
        check(() -> app.diagrams.edit(items));
        app.dialogs.edit((Connection c) -> c.setEnds(item, base));
        check(() -> app.diagrams.edit(parent));
        assertSame(item, parent.getFrom());
        app.undoAll();
        assertSame(order, parent.getFrom());
        assertTrue(diagram.getElements().contains(items));
    }

    @Test
    void anEditWithoutADifferenceLeavesNoTrace() {
        app.dialogs.edit((Interclass box) -> { }).edit((Connection c) -> { }).answer(order.getStyle());
        app.diagrams.edit(order);
        app.diagrams.edit(items);
        app.diagrams.editStyle(diagram, List.of(order, items));
        app.diagrams.resetSize(diagram, List.of(order));
        app.projects.rename(shop, "shop");
        assertFalse(app.commands.canUndo());
        assertFalse(project.isChanged());
    }

    @Test
    void aNewChangeForgetsWhatWasUndone() {
        app.projects.rename(shop, "one");
        app.commands.undo();
        assertTrue(app.commands.canRedo());
        app.projects.rename(shop, "two");
        assertFalse(app.commands.canRedo());
        assertTrue(app.commands.redo().isEmpty());
    }

    @Test
    void theHistoryHasALimit() {
        for (int i = 0; i < CommandManager.HISTORY_LENGTH + 5; i++) {
            app.projects.rename(shop, "name" + i);
        }
        app.undoAll();
        assertEquals("name4", shop.getName());
        assertTrue(project.isChanged());
        assertTrue(app.commands.undo().isEmpty());
    }

    private static LongStream seeds() {
        return LongStream.rangeClosed(1, Long.getLong("classycraft.randomSequences", 20));
    }

    /** Any sequence of changes can be taken back step by step to the start, and done again to the end. */
    @ParameterizedTest
    @MethodSource("seeds")
    void randomSequences(long seed) {
        RandomModels random = new RandomModels(seed);
        app.with(random.project());
        List<String> states = new ArrayList<>(List.of(app.snapshot()));
        for (int i = 0; i < 80; i++) {
            changeSomething(random);
            app.takeProblems();
            String now = app.snapshot();
            if (app.commands.canUndo() && !now.equals(states.getLast())) {
                states.add(now);
            } else {
                assertEquals(states.getLast(), now, "a refused change must leave no trace");
            }
            // Go back and forth in between, as people do.
            if (states.size() > 3 && random.number(8) == 0) {
                app.commands.undo();
                app.commands.undo();
                assertEquals(states.get(states.size() - 3), app.snapshot());
                app.commands.redo();
                app.commands.redo();
                assertEquals(now, app.snapshot());
            }
        }
        assertTrue(states.size() > 30, "only " + states.size() + " changes happened");
        for (int i = states.size() - 2; i >= 0; i--) {
            app.commands.undo();
            assertEquals(states.get(i), app.snapshot(), "after undoing change " + (i + 1));
        }
        assertFalse(app.commands.canUndo());
        for (int i = 1; i < states.size(); i++) {
            app.commands.redo();
            assertEquals(states.get(i), app.snapshot(), "after doing change " + i + " again");
        }
        assertFalse(app.commands.canRedo());
        app.undoAll();
        assertEquals(states.getFirst(), app.snapshot());
    }

    private void changeSomething(RandomModels random) {
        List<ClassyNode> all = app.explorer.stream().filter(n -> n != app.explorer).toList();
        List<Diagram> diagrams = all.stream().filter(Diagram.class::isInstance).map(Diagram.class::cast).toList();
        if (diagrams.isEmpty() || random.number(12) == 0) {
            changeTree(random, all);
            return;
        }
        Diagram place = random.pick(diagrams);
        List<DiagramElement> elements = place.getElements();
        FakeDialogs dialogs = app.dialogs;
        if (elements.isEmpty() || random.number(4) == 0) {
            dialogs.edit((Interclass box) -> {
                random.change(box);
                box.setName("Class" + random.number(1000));
            }).answer(FakeDialogs.CANCEL);
            app.diagrams.insert(place, random.pick(List.of(InterclassType.values())),
                    new Position(random.number(800), random.number(800)));
            dialogs.clear();
            return;
        }
        List<DiagramElement> some = elements.stream().filter(e -> random.number(3) == 0).toList();
        List<Interclass> boxes = some.stream().filter(Interclass.class::isInstance)
                .map(Interclass.class::cast).toList();
        DiagramElement one = random.pick(elements);
        switch (random.number(14)) {
            case 0 -> app.diagrams.delete(place, some);
            case 1 -> app.diagrams.duplicate(place, some);
            case 2 -> {
                app.diagrams.copy(place, some);
                if (app.diagrams.canPaste()) {
                    app.diagrams.paste(random.pick(diagrams));
                }
            }
            case 3 -> app.diagrams.cut(place, some);
            case 4 -> {
                Map<Interclass, Position> before = DiagramController.positions(boxes);
                Map<Interclass, Position> after = new LinkedHashMap<>();
                boxes.forEach(b -> after.put(b, new Position(random.number(900), random.number(900))));
                if (!boxes.isEmpty()) {
                    app.diagrams.move(place, before, after);
                }
            }
            case 5 -> app.diagrams.rotate(place, boxes, 90);
            case 6 -> app.diagrams.align(place, boxes, random.pick(List.of(Alignment.values())));
            case 7 -> app.diagrams.distribute(place, boxes, random.number(2) == 0);
            case 8 -> app.diagrams.arrange(place);
            case 9 -> {
                dialogs.answer(random.style());
                app.diagrams.editStyle(place, some);
                dialogs.clear();
            }
            case 10, 11 -> {
                if (one instanceof Interclass) {
                    dialogs.edit((Interclass box) -> random.change(box));
                } else {
                    Connection other = random.connection(place);
                    dialogs.answer(other == null ? FakeDialogs.CANCEL : other);
                }
                dialogs.answer(FakeDialogs.CANCEL);
                app.diagrams.edit(one);
                dialogs.clear();
            }
            case 12 -> app.projects.rename(one, "Renamed" + random.number(50));
            default -> {
                Connection wish = random.connection(place);
                if (wish != null) {
                    dialogs.edit((Connection c) -> c.setName("x")).answer(FakeDialogs.CANCEL);
                    app.diagrams.connect(place, wish.getType(), wish.getFrom(), wish.getTo());
                    dialogs.clear();
                }
            }
        }
    }

    private void changeTree(RandomModels random, List<ClassyNode> all) {
        FakeDialogs dialogs = app.dialogs;
        ClassyNode node = all.isEmpty() ? null : random.pick(all);
        switch (random.number(5)) {
            case 0 -> {
                dialogs.answer(new ProjectDetails("Project" + random.number(99), "Me", home), FakeDialogs.CANCEL);
                app.projects.newProject();
            }
            case 1 -> {
                if (node instanceof Project || node instanceof PackageNode) {
                    dialogs.answer("package" + random.number(99), FakeDialogs.CANCEL);
                    app.projects.addPackage((ClassyNodeComposite) node);
                }
            }
            case 2 -> {
                if (node instanceof PackageNode packageNode) {
                    dialogs.answer(new DiagramDetails("diagram" + random.number(99), new Template("State", null)),
                            FakeDialogs.CANCEL);
                    app.projects.addDiagram(packageNode);
                }
            }
            case 3 -> {
                if (node != null && !(node instanceof Project)) {
                    app.projects.remove(node);
                }
            }
            default -> {
                if (node != null) {
                    app.projects.rename(node, "Other" + random.number(99));
                }
            }
        }
        dialogs.clear();
    }
}
