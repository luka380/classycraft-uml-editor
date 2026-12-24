package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.controller.Printer;
import io.github.luka380.classycraft.export.DiagramPage;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;

/** Prints with the print window of the system. */
class SwingPrinter implements Printer {

    @Override
    public boolean isAvailable() {
        return PrinterJob.lookupPrintServices().length > 0;
    }

    @Override
    public boolean print(String jobName, DiagramPage page) throws PrinterException {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(jobName);
        PageFormat format = job.defaultPage();
        format.setOrientation(page.isWide() ? PageFormat.LANDSCAPE : PageFormat.PORTRAIT);
        job.setPrintable(page, format);
        if (!job.printDialog()) {
            return false;
        }
        job.print();
        return true;
    }
}
