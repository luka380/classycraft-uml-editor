package io.github.luka380.classycraft.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ContainerNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TextNode;
import io.github.luka380.classycraft.RandomModels;
import io.github.luka380.classycraft.export.CodeProblemsException;
import io.github.luka380.classycraft.export.JavaCodeGenerator;
import io.github.luka380.classycraft.painter.DiagramScene;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Damages valid files on purpose. The answer is always a project that works or a message. */
class DamagedFileTest {

    private static final int FILES = Integer.getInteger("classycraft.randomFiles", 6000);

    private final ObjectMapper mapper = new ObjectMapper();
    private final Serializer serializer = new Serializer();

    private static String project(String elements) {
        return "{\"format\":\"classycraft-project\",\"version\":1,\"project\":{\"name\":\"P\",\"author\":\"A\","
                + "\"children\":[{\"kind\":\"package\",\"name\":\"p\",\"children\":[" + elements + "]}]}}";
    }

    private static String box(String more) {
        return project("{\"kind\":\"diagram\",\"name\":\"d\",\"elements\":[{\"kind\":\"box\",\"type\":\"CLASS\","
                + "\"name\":\"A\",\"visibility\":\"PUBLIC\"," + more + "}]}");
    }

    /** JSON allows {@code null} where nobody expects it. */
    @ParameterizedTest
    @ValueSource(strings = {"\"attributes\":[null]", "\"methods\":[null]", "\"constructors\":[null]",
        "\"constructors\":[{\"visibility\":\"PUBLIC\",\"parameters\":[null]}]",
        "\"methods\":[{\"visibility\":\"PUBLIC\",\"name\":\"m\",\"returnType\":\"int\",\"methodKind\":\"NORMAL\","
                + "\"parameters\":[null]}]", "\"typeParameters\":[null]"})
    void anEmptyEntryInAListIsNamed(String member) {
        String message = assertThrows(FileFormatException.class, () -> serializer.readProject(
                box(member).getBytes(StandardCharsets.UTF_8))).getMessage();
        assertTrue(message.endsWith(" is missing."), message);
    }

    @Test
    void randomlyChangedContentGivesAMessageOrAWorkingProject() throws Exception {
        List<JsonNode> good = new ArrayList<>();
        good.add(mapper.readTree(Files.readAllBytes(Path.of("examples/web-shop.classyp"))));
        for (int seed = 0; seed < 20; seed++) {
            good.add(mapper.readTree(serializer.toBytes(new RandomModels(seed).project())));
        }
        int refused = 0;
        for (int seed = 0; seed < FILES; seed++) {
            RandomModels random = new RandomModels(seed);
            JsonNode content = random.pick(good).deepCopy();
            for (int i = 0; i <= random.number(3); i++) {
                damage(content, random);
            }
            Project project;
            try {
                project = serializer.readProject(mapper.writeValueAsBytes(content));
            } catch (FileFormatException e) {
                refused++;
                assertFalse(e.getMessage().equals("The file is damaged or was not made by ClassyCraft."),
                        "seed " + seed + ": something unexpected went wrong");
                continue;
            }
            checkThatItWorks(project);
        }
        assertTrue(refused > FILES / 3 && refused < FILES, refused + " files were refused");
    }

    private void checkThatItWorks(Project project) throws IOException {
        assertEquals(Snapshot.of(project), Snapshot.of(serializer.readProject(serializer.toBytes(project))));
        project.stream().filter(Diagram.class::isInstance).map(Diagram.class::cast)
                .forEach(diagram -> new DiagramScene(diagram).getPageBounds());
        try {
            new JavaCodeGenerator().generate(project);
        } catch (CodeProblemsException e) {
            assertFalse(e.getProblems().isEmpty());
        }
    }

    /** Changes one random place: something is removed, doubled, exchanged or becomes nonsense. */
    private void damage(JsonNode root, RandomModels random) {
        List<ContainerNode<?>> places = new ArrayList<>();
        collect(root, places);
        ContainerNode<?> place = random.pick(places);
        List<JsonNode> strange = List.of(mapper.nullNode(), mapper.createArrayNode(), mapper.createObjectNode(),
                mapper.createArrayNode().addNull(), TextNode.valueOf(""), TextNode.valueOf("\u0000<html>"),
                TextNode.valueOf("x".repeat(150)), mapper.getNodeFactory().numberNode(-1),
                mapper.getNodeFactory().numberNode(Integer.MAX_VALUE), mapper.getNodeFactory().numberNode(0.5),
                mapper.getNodeFactory().booleanNode(true), random.pick(places).deepCopy());
        JsonNode value = random.pick(strange);
        if (place instanceof ObjectNode object && !object.isEmpty()) {
            String field = random.pick(IntStream.range(0, object.size()).mapToObj(i -> {
                var names = object.fieldNames();
                IntStream.range(0, i).forEach(j -> names.next());
                return names.next();
            }).toList());
            if (random.number(4) == 0) {
                object.remove(field);
            } else {
                object.set(field, value);
            }
        } else if (place instanceof ArrayNode array) {
            int index = array.isEmpty() ? 0 : random.number(array.size());
            switch (random.number(3)) {
                case 0 -> array.insert(index, value);
                case 1 -> array.remove(index);
                default -> array.add(array.isEmpty() ? value : array.get(index).deepCopy());
            }
        }
    }

    private static void collect(JsonNode node, List<ContainerNode<?>> places) {
        if (node instanceof ContainerNode<?> container) {
            places.add(container);
            node.forEach(child -> collect(child, places));
        }
    }

    /** Each diagram is a chain of parents, which is slow to check in a careless way. */
    @Test
    void aLargeFileIsReadInAReasonableTime() {
        String boxes = IntStream.range(0, 1000).mapToObj(i -> "{\"kind\":\"box\",\"type\":\"CLASS\",\"name\":\"C" + i
                + "\",\"visibility\":\"PUBLIC\"}").collect(Collectors.joining(","));
        String parents = IntStream.range(1, 1000).mapToObj(i -> "{\"kind\":\"connection\",\"type\":\"GENERALIZATION\","
                + "\"from\":\"C" + i + "\",\"to\":\"C" + (i - 1) + "\"}").collect(Collectors.joining(","));
        String content = project(IntStream.range(0, 45).mapToObj(i -> "{\"kind\":\"diagram\",\"name\":\"d" + i
                + "\",\"elements\":[" + boxes + "," + parents + "]}").collect(Collectors.joining(",")));
        Project project = assertTimeoutPreemptively(Duration.ofSeconds(15),
                () -> serializer.readProject(content.getBytes(StandardCharsets.UTF_8)));
        assertEquals(2 + 45 * 2000, project.stream().count());
    }
}
