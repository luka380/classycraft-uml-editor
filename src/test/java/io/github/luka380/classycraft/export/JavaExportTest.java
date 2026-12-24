package io.github.luka380.classycraft.export;

import static io.github.luka380.classycraft.Uml.abstractClass;
import static io.github.luka380.classycraft.Uml.association;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.ConnectionType;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Visibility;
import io.github.luka380.classycraft.storage.Serializer;
import io.github.luka380.classycraft.storage.TemplateGallery;
import io.github.luka380.classycraft.storage.TemplateGallery.Template;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Every test here gives the generated code to the real Java compiler. */
class JavaExportTest {

    @TempDir
    private Path folder;

    private Path classes() {
        return folder.resolve("classes");
    }

    private void export(Project project) throws Exception {
        new JavaExporter().prepare(project, folder).run();
        assertEquals("", Compiler.compile(JavaExporter.folderFor(project, folder), classes()));
    }

    /** One package "shop" with one diagram "Main", so that the classes are in {@code shop.main}. */
    private void exportElements(ClassyNode... elements) throws Exception {
        export(project("P", pack("shop", diagram("Main", elements))));
    }

    private String code(String path) throws IOException {
        return Files.readString(folder.resolve("p").resolve(path));
    }

    private void assertContains(String path, String... parts) throws IOException {
        String code = code(path);
        for (String part : parts) {
            assertTrue(code.contains(part), () -> "\"" + part + "\" is missing in\n" + code);
        }
    }

    @Test
    void members() throws Exception {
        exportElements(umlClass("Account", "-owner: String", "#count: int {static}", "+open: boolean", "~rate: double",
                "+Account(owner: String, rate: double)", "-Account()",
                "+deposit(amount: double): void", "+count(): int {static}", "#initial(): char", "~all(): long[]"));
        assertContains("shop/main/Account.java", "package shop.main;", "public class Account {",
                "    private String owner;", "    protected static int count;", "    public boolean open;",
                "    double rate;", "    public Account(String owner, double rate) {", "    private Account() {",
                "    public void deposit(double amount) {", "    public static int count() {",
                "    protected char initial() {", "    long[] all() {");
    }

    @Test
    void inheritanceBringsConstructorsAndMissingMethods() throws Exception {
        Interclass shape = abstractClass("Shape", "#Shape(name: String)", "+area(): double {abstract}",
                "+name(): String");
        Interclass drawable = umlInterface("Drawable", "+draw(depth: int): void", "+hide(): void {default}");
        Interclass circle = umlClass("Circle", "-radius: double");
        Interclass square = umlClass("Square", "+Square(side: double)", "+area(): double");
        exportElements(shape, drawable, circle, square, generalization(circle, shape), generalization(square, shape),
                generalization(circle, drawable));
        assertContains("shop/main/Shape.java", "public abstract class Shape {", "public abstract double area();");
        assertContains("shop/main/Circle.java", "public class Circle extends Shape implements Drawable {",
                "super(", "@Override", "public double area() {", "public void draw(int depth) {");
        assertFalse(code("shop/main/Circle.java").contains("hide"), "a default method need not be written");
        assertContains("shop/main/Square.java", "public Square(double side) {", "super(");
        assertContains("shop/main/Drawable.java", "public interface Drawable {", "void draw(int depth);",
                "default void hide() {");
    }

    @Test
    void enums() throws Exception {
        Interclass color = umlEnum("Color", "RED", "GREEN");
        Interclass named = umlInterface("Named", "+label(): String");
        exportElements(color, named, umlEnum("Nothing"), generalization(color, named));
        assertContains("shop/main/Color.java", "public enum Color implements Named {", "RED", "GREEN",
                "public String label() {");
        assertContains("shop/main/Nothing.java", "public enum Nothing {");
    }

    @Test
    void associationsBecomeFieldsAndDependenciesComments() throws Exception {
        Interclass order = umlClass("Order");
        Interclass item = umlClass("Item");
        Interclass customer = umlClass("Customer");
        exportElements(order, item, customer,
                association(ConnectionType.COMPOSITION, order, item, "items", Multiplicity.MANY),
                association(ConnectionType.AGGREGATION, order, customer, "customer", Multiplicity.ONE),
                association(ConnectionType.AGGREGATION, order, order, "previous", Multiplicity.ONE),
                connect(ConnectionType.DEPENDENCY, customer, item));
        assertContains("shop/main/Order.java", "import java.util.List;", "private List<Item> items;",
                "private Customer customer;", "private Order previous;");
        assertContains("shop/main/Customer.java", "Depends on Item.");
    }

    @Test
    void collectionsAndGenerics() throws Exception {
        Interclass repository = umlInterface("Repository<T, K>", "+find(key: K): Optional<T>", "+all(): Collection<T>",
                "+index(): Map<K, List<T>>");
        Interclass order = umlClass("Order", "-tags: Set<String>", "-prices: Map<String, List<Double>>",
                "-when: LocalDate");
        Interclass orders = umlClass("Orders");
        Interclass cache = umlClass("Cache<T, K>");
        Interclass box = umlClass("Box<T>", "-value: T", "+Box(value: T)", "+get(): T");
        exportElements(repository, order, orders, cache, box, generalization(orders, repository, "Order", "Long"),
                generalization(cache, repository, "T", "K"));
        assertContains("shop/main/Order.java", "import java.time.LocalDate;", "private Set<String> tags;",
                "private Map<String, List<Double>> prices;");
        assertContains("shop/main/Orders.java", "implements Repository<Order, Long>",
                "public Optional<Order> find(Long key)", "public Map<Long, List<Order>> index()");
        assertContains("shop/main/Cache.java", "public class Cache<T, K> implements Repository<T, K>");
    }

    @Test
    void packagesAndImports() throws Exception {
        export(project("P",
                pack("Order Management", diagram("Core", umlClass("Order", "-customer: Customer", "-state: State"),
                        umlEnum("State", "NEW")),
                        pack("class", diagram("2nd part", umlClass("Helper", "-order: Order")))),
                pack("people", diagram("Core", umlClass("Customer"), umlEnum("Role", "ADMIN")))));
        assertContains("order_management/core/Order.java", "package order_management.core;",
                "import people.core.Customer;", "private State state;");
        assertContains("order_management/class_/_2nd_part/Helper.java", "package order_management.class_._2nd_part;",
                "import order_management.core.Order;");
    }

    /** The user's own class List must win over java.util.List, and String must stay String. */
    @Test
    void classesWithNamesFromTheLibrary() throws Exception {
        Interclass list = umlClass("List", "-size: int");
        Interclass item = umlClass("Item", "-mine: List", "-name: String");
        exportElements(list, item, association(ConnectionType.COMPOSITION, item, list, "lists", Multiplicity.MANY));
        assertContains("shop/main/Item.java", "private List mine;", "private java.util.List<List> lists;");
    }

    @Test
    void packageVisibilityWorksInsideOneDiagram() throws Exception {
        Interclass hidden = umlClass("Hidden");
        hidden.setVisibility(Visibility.PACKAGE);
        exportElements(hidden, umlClass("User", "-hidden: Hidden"));
        assertContains("shop/main/Hidden.java", "\nclass Hidden {");
    }

    @Test
    void aDescriptionCannotEscapeFromItsComment() throws Exception {
        Interclass order = umlClass("Order");
        order.setDescription("An order */ static int x; /*\n\\u002a/ @Override <b>bold</b>");
        exportElements(order);
        assertContains("shop/main/Order.java", "An order");
    }

    @Test
    void theBuiltInTemplatesCompileAndRun() throws Exception {
        TemplateGallery gallery = new TemplateGallery(new Serializer(), folder.resolve("templates"));
        Project project = project("P");
        for (Template template : gallery.getTemplates()) {
            project.addChild(pack(template.name(), gallery.load(template)));
        }
        export(project);
        try (URLClassLoader loader = new URLClassLoader(new URL[] {classes().toUri().toURL()})) {
            Class<?> composite = loader.loadClass("composite." + findPart() + ".Composite");
            Object object = composite.getDeclaredConstructor().newInstance();
            composite.getMethod("operation").invoke(object);
        }
    }

    private String findPart() throws IOException {
        try (var files = Files.list(folder.resolve("p/composite"))) {
            return files.findFirst().orElseThrow().getFileName().toString();
        }
    }

    // ---- diagrams that cannot become Java ----

    private void assertProblem(String part, ClassyNode... elements) {
        CodeProblemsException problem =
                assertThrows(CodeProblemsException.class, () -> exportElements(elements));
        assertTrue(problem.getMessage().contains(part), problem.getMessage());
        assertFalse(Files.exists(folder.resolve("p")), "nothing may be written");
    }

    /** The compiler would refuse every one of these, or needs a special option for it. */
    @ParameterizedTest
    @ValueSource(strings = {"java.util.concurrent.ConcurrentLinkedQueue<String, String>",
        "java.util.EnumMap<String, String>", "java.util.EnumMap<Shape, String>", "java.util.EnumSet<String>",
        "java.util.EnumSet<? extends String>", "java.util.EnumSet<int[]>",
        "java.util.concurrent.atomic.AtomicInteger<String>", "java.util.JumboEnumSet", "java.util.Map$Entry",
        "java.util.Map.Nothing", "java.util.HashMap.Node", "java.util.concurrent.StructuredTaskScope",
        "java.lang.foreign.Arena", "java.util.EnumMap<Color>", "org.w3c.dom.Nothing", "org.w3c.dom",
        "jdk.internal.misc.Unsafe", "com.fasterxml.jackson.databind.ObjectMapper"})
    void typesOfJavaThatWouldNotCompileAreRefused(String type) {
        assertProblem("in x, ", umlClass("Shape", "-x: " + type), umlEnum("Color", "RED"));
    }

    @Test
    void typesOfJavaWithNestedClassesAndBounds() throws Exception {
        exportElements(umlEnum("Color", "RED"), umlClass("Shape", "-a: java.util.Map.Entry<String, Color>",
                "-b: Map.Entry<String, int[]>", "-c: java.util.EnumMap<Color, List<Shape>>",
                "-d: java.util.EnumSet<java.time.Month>", "-e: java.util.EnumSet<? extends Color>",
                "-f: Thread.State", "-g: java.util.concurrent.ConcurrentLinkedQueue<Shape>",
                "-h: java.util.concurrent.DelayQueue<java.util.concurrent.RunnableScheduledFuture<String>>",
                "-i: java.util.EnumMap", "-j: java.util.stream.BaseStream<String, Stream<String>>"));
        assertContains("shop/main/Shape.java", "import java.util.Map.Entry;", "EnumMap<Color, List<Shape>> c;");
    }

    /** Not every class of Java is in a package that starts with "java". */
    @Test
    void typesOfJavaInOtherPackages() throws Exception {
        exportElements(umlClass("Shape", "-a: org.w3c.dom.Document", "-b: List<org.xml.sax.InputSource>",
                "-c: org.ietf.jgss.Oid", "-d: com.sun.net.httpserver.HttpServer"));
        assertContains("shop/main/Shape.java", "import org.w3c.dom.Document;", "List<InputSource> b;");
    }

    @Test
    void problemsAreExplainedAndNothingIsWritten() {
        assertProblem("Ordr", umlClass("Order"), umlClass("Bill", "-order: Ordr"));
        Interclass parent = umlClass("Parent", "-Parent()");
        Interclass child = umlClass("Child");
        assertProblem("no constructor", parent, child, generalization(child, parent));
        Interclass loud = umlInterface("Loud", "+play(): void");
        Interclass player = umlClass("Player", "+play(): int");
        assertProblem("play", loud, player, generalization(player, loud));
    }

    @Test
    void allProblemsAreListedAtOnce() {
        Project project = project("P", pack("p", diagram("d", umlClass("A", "-x: Foo"), umlClass("B", "-y: Bar"))));
        CodeProblemsException problem =
                assertThrows(CodeProblemsException.class, () -> new JavaExporter().prepare(project, folder));
        assertEquals(2, problem.getProblems().size());
    }

    @Test
    void theStartOfEveryFileSaysWhereItComesFrom() throws Exception {
        exportElements(umlClass("A"), umlEnum("B"));
        assertTrue(code("shop/main/A.java").startsWith(JavaExporter.FIRST_LINE));
        assertTrue(code("shop/main/B.java").startsWith(JavaExporter.FIRST_LINE));
    }
}
