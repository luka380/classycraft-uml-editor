package io.github.luka380.classycraft;

import io.github.luka380.classycraft.core.ApplicationFramework;
import io.github.luka380.classycraft.core.Gui;
import io.github.luka380.classycraft.view.SwingGui;
import java.awt.GraphicsEnvironment;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Optional;

/** Starts ClassyCraft. */
public final class Main {

    private Main() {
    }

    /** @param args optionally the project file to open */
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("ClassyCraft needs a screen.");
            System.exit(1);
        }
        Optional<Path> project = Arrays.stream(args).findFirst().map(Path::of);
        Gui gui = new SwingGui(new ApplicationFramework(ApplicationFramework.defaultHome()));
        gui.start(project);
    }
}
