package io.github.luka380.classycraft.view;

import io.github.luka380.classycraft.state.Tool;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;

/** Carries a tool from the toolbar to the diagram while it is dragged. */
record ToolTransfer(Tool tool) implements Transferable {

    static final DataFlavor FLAVOR = new DataFlavor(Tool.class, "ClassyCraft tool");

    @Override
    public DataFlavor[] getTransferDataFlavors() {
        return new DataFlavor[] {FLAVOR};
    }

    @Override
    public boolean isDataFlavorSupported(DataFlavor flavor) {
        return FLAVOR.equals(flavor);
    }

    @Override
    public Tool getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
        if (!isDataFlavorSupported(flavor)) {
            throw new UnsupportedFlavorException(flavor);
        }
        return tool;
    }
}
