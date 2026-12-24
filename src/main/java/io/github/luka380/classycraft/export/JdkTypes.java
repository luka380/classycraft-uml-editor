package io.github.luka380.classycraft.export;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.stream.Stream;

/**
 * What the exporter knows about Java's own classes.
 *
 * <p>Type names come from project files, which are not trusted. No class is therefore ever loaded
 * by a name from a diagram: simple names are looked up in a fixed table and full names only as
 * files in the Java runtime image.
 */
final class JdkTypes {

    /** Package, then the classes that can be written with their simple name; a number is the count of type parameters. */
    private static final Map<String, String> TABLE = Map.of(
            "java.lang", "Object String Integer Long Short Byte Character Boolean Double Float Number Void Math "
                    + "CharSequence StringBuilder StringBuffer Runnable Thread Throwable Exception RuntimeException "
                    + "Error IllegalArgumentException IllegalStateException UnsupportedOperationException Process "
                    + "Cloneable AutoCloseable Iterable:1 Comparable:1 Class:1 ThreadLocal:1 Record Override",
            "java.util", "List:1 ArrayList:1 LinkedList:1 Collection:1 Set:1 HashSet:1 LinkedHashSet:1 TreeSet:1 "
                    + "SortedSet:1 NavigableSet:1 Queue:1 Deque:1 ArrayDeque:1 PriorityQueue:1 Vector:1 Stack:1 "
                    + "Iterator:1 ListIterator:1 Comparator:1 Optional:1 Map:2 HashMap:2 LinkedHashMap:2 TreeMap:2 "
                    + "SortedMap:2 NavigableMap:2 Hashtable:2 WeakHashMap:2 Date Calendar UUID Locale Random "
                    + "Scanner Properties BitSet Currency Timer OptionalInt OptionalLong OptionalDouble",
            "java.util.function", "Function:2 BiFunction:3 Supplier:1 Consumer:1 BiConsumer:2 Predicate:1 "
                    + "BiPredicate:2 UnaryOperator:1 BinaryOperator:1",
            "java.util.stream", "Stream:1 IntStream LongStream DoubleStream",
            "java.util.concurrent", "Callable:1 Future:1 CompletableFuture:1 Executor ExecutorService "
                    + "BlockingQueue:1 ConcurrentMap:2 ConcurrentHashMap:2 CountDownLatch TimeUnit",
            "java.time", "LocalDate LocalDateTime LocalTime Instant Duration Period ZonedDateTime ZoneId "
                    + "OffsetDateTime DayOfWeek Month Year",
            "java.math", "BigDecimal BigInteger",
            "java.io", "File InputStream OutputStream Reader Writer IOException Serializable PrintStream "
                    + "BufferedReader BufferedWriter Closeable",
            "java.nio.file", "Path",
            "java.net", "URI URL Socket ServerSocket InetAddress");

    private static final Map<String, String> FULL_NAMES = new HashMap<>();
    private static final Map<String, Integer> PARAMETER_COUNTS = new HashMap<>();

    static {
        TABLE.forEach((packageName, classes) -> {
            for (String entry : classes.split(" ")) {
                String[] parts = entry.split(":");
                String fullName = packageName + "." + parts[0];
                FULL_NAMES.put(parts[0], fullName);
                PARAMETER_COUNTS.put(fullName, parts.length == 1 ? 0 : Integer.parseInt(parts[1]));
            }
        });
    }

    private JdkTypes() {
    }

    /** The full name of a well-known class, or {@code null}. */
    static String findFullName(String simpleName) {
        return FULL_NAMES.get(simpleName);
    }

    /** The number of type parameters, if the class is in the table. */
    static OptionalInt parameterCount(String fullName) {
        Integer count = PARAMETER_COUNTS.get(fullName);
        return count == null ? OptionalInt.empty() : OptionalInt.of(count);
    }

    /** Whether the Java runtime contains a class with this full name. */
    static boolean exists(String fullName) {
        if (PARAMETER_COUNTS.containsKey(fullName)) {
            return true;
        }
        int dot = fullName.lastIndexOf('.');
        String packageName = fullName.substring(0, dot);
        if (!packageName.startsWith("java.") && !packageName.startsWith("javax.")) {
            return false;
        }
        String file = fullName.replace('.', '/') + ".class";
        return modulesOf(packageName).stream().anyMatch(module -> Files.exists(module.resolve(file)));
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

    /**
     * Whether one well-known class is a subclass of another. Only classes from the fixed table are
     * loaded, never one that merely has its name in a diagram.
     */
    static boolean isSubclass(String fullName, String superName) {
        if (!PARAMETER_COUNTS.containsKey(fullName) || !PARAMETER_COUNTS.containsKey(superName)) {
            return false;
        }
        try {
            ClassLoader loader = ClassLoader.getPlatformClassLoader();
            return Class.forName(superName, false, loader)
                    .isAssignableFrom(Class.forName(fullName, false, loader));
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}
