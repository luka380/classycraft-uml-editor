package io.github.luka380.classycraft.controller;

import io.github.luka380.classycraft.export.DiagramPage;
import java.awt.print.PrinterException;

/** Sends a page to a printer of this computer. */
public interface Printer {

    boolean isAvailable();

    /** @return false if the user cancelled */
    boolean print(String jobName, DiagramPage page) throws PrinterException;
}
