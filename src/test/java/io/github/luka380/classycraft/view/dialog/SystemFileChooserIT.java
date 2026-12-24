package io.github.luka380.classycraft.view.dialog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.EventQueue;
import java.awt.FileDialog;
import java.awt.Frame;
import java.awt.Robot;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import javax.swing.filechooser.FileNameExtensionFilter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Uses the file windows of Linux. A Mac opens its own ones through the same calls. */
class SystemFileChooserIT {

    private static final FileNameExtensionFilter FILTER = new FileNameExtensionFilter("Project", "classyp");

    @TempDir
    private Path folder;
    private Frame owner;
    private Robot robot;

    @BeforeEach
    void start() throws Exception {
        robot = new Robot();
        robot.setAutoDelay(20);
        owner = new Frame();
        owner.setSize(300, 200);
        owner.setVisible(true);
    }

    @AfterEach
    void stop() {
        Arrays.stream(Window.getWindows()).forEach(Window::dispose);
    }

    private Optional<Path> answer(int key, Function<FileChooser, Optional<Path>> question) throws Exception {
        CompletableFuture<Optional<Path>> answer = new CompletableFuture<>();
        EventQueue.invokeLater(() -> answer.complete(question.apply(new SystemFileChooser(owner))));
        long end = System.nanoTime() + Duration.ofSeconds(15).toNanos();
        while (Arrays.stream(Window.getWindows()).noneMatch(w -> w instanceof FileDialog && w.isShowing())) {
            assertTrue(System.nanoTime() < end, "the window did not open");
            robot.delay(50);
        }
        robot.delay(500);
        robot.keyPress(key);
        robot.keyRelease(key);
        return answer.get(15, TimeUnit.SECONDS);
    }

    @Test
    void theSuggestionCanBeAcceptedOrRefused() throws Exception {
        Path suggestion = folder.resolve("shop.classyp");
        assertEquals(Optional.of(suggestion),
                answer(KeyEvent.VK_ENTER, c -> c.chooseToSave("Save", suggestion, List.of(FILTER))));
        assertEquals(Optional.empty(),
                answer(KeyEvent.VK_ESCAPE, c -> c.chooseToSave("Save", suggestion, List.of(FILTER))));
    }

    @Test
    void openingCanBeCancelled() throws Exception {
        Files.writeString(folder.resolve("shop.classyp"), "x");
        assertEquals(Optional.empty(), answer(KeyEvent.VK_ESCAPE, c -> c.chooseToOpen("Open", folder, FILTER)));
        assertEquals(Optional.empty(), answer(KeyEvent.VK_ESCAPE, c -> c.chooseFolder("Folder", folder)));
    }
}
