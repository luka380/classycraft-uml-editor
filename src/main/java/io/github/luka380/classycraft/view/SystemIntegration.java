package io.github.luka380.classycraft.view;

import java.awt.Desktop;
import java.awt.Image;
import java.awt.Taskbar;

/** What a Mac does outside of the window: the application menu and the icon in the Dock. */
final class SystemIntegration {

    private SystemIntegration() {
    }

    /** Whether the system has a "Quit" of its own, so that the menu needs none. */
    static boolean hasQuitMenu() {
        return isSupported(Desktop.Action.APP_QUIT_HANDLER);
    }

    /** Quitting from the application menu must not go past the question about unsaved changes. */
    static void connect(Runnable quit, Runnable about, Image icon) {
        if (hasQuitMenu()) {
            Desktop.getDesktop().setQuitHandler((event, response) -> {
                response.cancelQuit();
                quit.run();
            });
        }
        if (isSupported(Desktop.Action.APP_ABOUT)) {
            Desktop.getDesktop().setAboutHandler(event -> about.run());
        }
        // A Mac does not use the icon of the window.
        if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
            Taskbar.getTaskbar().setIconImage(icon);
        }
    }

    private static boolean isSupported(Desktop.Action action) {
        return Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(action);
    }
}
