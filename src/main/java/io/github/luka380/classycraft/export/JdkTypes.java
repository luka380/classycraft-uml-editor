package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.JavaType.Wildcard;
import java.io.IOException;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;

/**
 * What the exporter knows about Java's own classes.
 *
 * <p>Type names come from project files, which are not trusted. A class is therefore only loaded from
 * the modules of Java itself, and only to look at it: none of its code runs.
 */
public final class JdkTypes {

    /** Package, then the classes that can be written with their simple name. */
    private static final Map<String, String> TABLE = Map.of(
            "java.lang", "Object String Integer Long Short Byte Character Boolean Double Float Number Void Math "
                    + "CharSequence StringBuilder StringBuffer Runnable Thread Throwable Exception RuntimeException "
                    + "Error IllegalArgumentException IllegalStateException UnsupportedOperationException Process "
                    + "Cloneable AutoCloseable Iterable Comparable Class ThreadLocal Record Override",
            "java.util", "List ArrayList LinkedList Collection Set HashSet LinkedHashSet TreeSet "
                    + "SortedSet NavigableSet Queue Deque ArrayDeque PriorityQueue Vector Stack "
                    + "Iterator ListIterator Comparator Optional Map HashMap LinkedHashMap TreeMap "
                    + "SortedMap NavigableMap Hashtable WeakHashMap Date Calendar UUID Locale Random "
                    + "Scanner Properties BitSet Currency Timer OptionalInt OptionalLong OptionalDouble",
            "java.util.function", "Function BiFunction Supplier Consumer BiConsumer Predicate "
                    + "BiPredicate UnaryOperator BinaryOperator",
            "java.util.stream", "Stream IntStream LongStream DoubleStream",
            "java.util.concurrent", "Callable Future CompletableFuture Executor ExecutorService "
                    + "BlockingQueue ConcurrentMap ConcurrentHashMap CountDownLatch TimeUnit",
            "java.time", "LocalDate LocalDateTime LocalTime Instant Duration Period ZonedDateTime ZoneId "
                    + "OffsetDateTime DayOfWeek Month Year",
            "java.math", "BigDecimal BigInteger",
            "java.io", "File InputStream OutputStream Reader Writer IOException Serializable PrintStream "
                    + "BufferedReader BufferedWriter Closeable",
            "java.nio.file", "Path",
            "java.net", "URI URL Socket ServerSocket InetAddress");

    /** Java 21 knows these packages and classes, but only compiles code with them after a special option. */
    private static final List<String> PREVIEW = List.of("com.sun.source.tree.AnyPatternTree",
            "java.lang.ScopedValue", "java.lang.StringTemplate", "java.lang.foreign",
            "java.lang.runtime.TemplateRuntime", "java.util.FormatProcessor",
            "java.util.concurrent.StructureViolationException", "java.util.concurrent.StructuredTaskScope");

    /** This program is not a module, so all of them belong to Java. The compiler sees the same ones. */
    private static final Set<Module> MODULES = ModuleLayer.boot().modules();

    private static final Map<String, String> FULL_NAMES = new HashMap<>();

    static {
        TABLE.forEach((packageName, classes) -> Arrays.stream(classes.split(" "))
                .forEach(name -> FULL_NAMES.put(name, packageName + "." + name)));
    }

    private JdkTypes() {
    }

    /** The full name of a well-known class. */
    public static Optional<String> findFullName(String simpleName) {
        return Optional.ofNullable(FULL_NAMES.get(simpleName));
    }

    /**
     * The class with this full name, if every program may use it. A nested class is written as in
     * Java, for example {@code java.util.Map.Entry}.
     */
    static Optional<Class<?>> find(String fullName) {
        if (PREVIEW.stream().anyMatch(p -> (fullName + ".").startsWith(p + "."))) {
            return Optional.empty();
        }
        for (int dot = fullName.lastIndexOf('.'); dot > 0; dot = fullName.lastIndexOf('.', dot - 1)) {
            String packageName = fullName.substring(0, dot);
            String className = fullName.substring(dot + 1).replace('.', '$');
            Class<?> found = MODULES.stream().filter(m -> m.getPackages().contains(packageName))
                    .map(m -> Class.forName(m, packageName + "." + className))
                    .filter(Objects::nonNull).findFirst().orElse(null);
            if (found != null) {
                return isUsable(found) && fullName.equals(found.getCanonicalName()) ? Optional.of(found)
                        : Optional.empty();
            }
        }
        return Optional.empty();
    }

    private static boolean isUsable(Class<?> type) {
        for (Class<?> c = type; c != null; c = c.getEnclosingClass()) {
            if (!Modifier.isPublic(c.getModifiers())) {
                return false;
            }
        }
        return type.getModule().isExported(type.getPackageName());
    }

    static boolean packageExists(String packageName) {
        return !modulesOf(packageName).isEmpty();
    }

    private static List<Path> modulesOf(String packageName) {
        FileSystem runtime = FileSystems.getFileSystem(URI.create("jrt:/"));
        Path links = runtime.getPath("/packages", packageName);
        if (!Files.isDirectory(links)) {
            return List.of();
        }
        try (Stream<Path> modules = Files.list(links)) {
            return modules.map(link -> runtime.getPath("/modules", link.getFileName().toString())).toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    // ---- generic types ----

    /** What the type parameters of a class must extend, as the given type arguments make it. */
    static List<List<JavaType>> bounds(Class<?> generic, List<JavaType> arguments) {
        Map<String, JavaType> values = valuesOf(generic, arguments);
        return Arrays.stream(generic.getTypeParameters()).map(parameter -> Arrays.stream(parameter.getBounds())
                .map(bound -> toJavaType(bound).substitute(values)).toList()).toList();
    }

    /** The parent class and the interfaces of a type, with their type arguments. */
    static List<JavaType> parentsOf(JavaType type) {
        Class<?> loaded = find(type.name()).orElse(null);
        if (loaded == null || loaded == Object.class) {
            return List.of();
        }
        List<Type> parents = new ArrayList<>(List.of(loaded.getGenericInterfaces()));
        // An interface has no parent class, but can still be used as an Object.
        parents.addFirst(Objects.requireNonNullElse(loaded.getGenericSuperclass(), Object.class));
        boolean raw = type.arguments().isEmpty() && loaded.getTypeParameters().length > 0;
        Map<String, JavaType> values = valuesOf(loaded, type.arguments());
        return parents.stream().map(JdkTypes::toJavaType)
                .map(parent -> raw ? Signature.erase(parent) : parent.substitute(values)).toList();
    }

    private static Map<String, JavaType> valuesOf(Class<?> generic, List<JavaType> arguments) {
        Map<String, JavaType> values = new HashMap<>();
        TypeVariable<?>[] parameters = generic.getTypeParameters();
        for (int i = 0; i < Math.min(parameters.length, arguments.size()); i++) {
            values.put(parameters[i].getName(), arguments.get(i));
        }
        return values;
    }

    private static JavaType toJavaType(Type type) {
        return switch (type) {
            case Class<?> c when c.isArray() -> arrayOf(toJavaType(c.getComponentType()));
            case Class<?> c -> JavaType.of(c.getCanonicalName());
            case GenericArrayType array -> arrayOf(toJavaType(array.getGenericComponentType()));
            case ParameterizedType generic -> toJavaType(generic.getRawType()).withArguments(
                    Arrays.stream(generic.getActualTypeArguments()).map(JdkTypes::toJavaType).toList());
            case WildcardType wildcard when wildcard.getLowerBounds().length > 0 ->
                    toJavaType(wildcard.getLowerBounds()[0]).withWildcard(Wildcard.SUPER);
            case WildcardType wildcard when wildcard.getUpperBounds()[0] == Object.class ->
                    new JavaType(Wildcard.ANY, "", List.of(), 0);
            case WildcardType wildcard -> toJavaType(wildcard.getUpperBounds()[0]).withWildcard(Wildcard.EXTENDS);
            case TypeVariable<?> parameter -> JavaType.of(parameter.getName());
            default -> throw new IllegalArgumentException("Unknown type " + type);
        };
    }

    private static JavaType arrayOf(JavaType type) {
        return new JavaType(type.wildcard(), type.name(), type.arguments(), type.dimensions() + 1);
    }
}
