package io.github.luka380.classycraft.view;

import com.formdev.flatlaf.FlatLightLaf;
import io.github.luka380.classycraft.core.ApplicationFramework;
import io.github.luka380.classycraft.core.Gui;
import io.github.luka380.classycraft.message.SystemEvent;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;
import javax.swing.SwingUtilities;

/** The user interface with Swing. */
public class SwingGui implements Gui {

    private static final int STACK_LINES = 12;

    private final ApplicationFramework framework;

    public SwingGui(ApplicationFramework framework) {
        this.framework = framework;
    }

    @Override
    public void start(Optional<Path> project) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");
        System.setProperty("apple.awt.application.name", "ClassyCraft");
        SwingUtilities.invokeLater(() -> {
            FlatLightLaf.setup();
            MainFrame frame = new MainFrame(framework);
            Thread.setDefaultUncaughtExceptionHandler((thread, error) ->
                    SwingUtilities.invokeLater(() -> report(error)));
            frame.setVisible(true);
            framework.loadSettings();
            framework.getMessageGenerator().generate(SystemEvent.APPLICATION_STARTED);
            project.ifPresent(frame::openFile);
        });
    }

    /** Nothing should end up here. If it does, the user and the log get to know where it happened. */
    private void report(Throwable error) {
        String place = Arrays.stream(error.getStackTrace()).limit(STACK_LINES).map(line -> "at " + line)
                .collect(Collectors.joining("\n"));
        framework.getMessageGenerator().generate(SystemEvent.UNEXPECTED_ERROR, error + "\n" + place);
    }
}
