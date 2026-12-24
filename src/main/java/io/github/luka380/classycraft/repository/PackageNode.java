package io.github.luka380.classycraft.repository;

import java.util.List;

/** A package. It contains diagrams and other packages. */
public class PackageNode extends ClassyNodeComposite {

    public PackageNode(String name) {
        super(name);
    }

    @Override
    public String getKind() {
        return "package";
    }

    @Override
    public boolean accepts(ClassyNode child) {
        return child instanceof PackageNode || child instanceof Diagram;
    }

    @Override
    public void addChild(ClassyNode child, int index) {
        if (child instanceof PackageNode packageNode) {
            Limits.requireAtMost(depth() + packageNode.height(), Limits.PACKAGE_DEPTH, "packages inside each other");
        }
        super.addChild(child, index);
    }

    /** The diagrams directly in this package, without those of its subpackages. */
    public List<Diagram> getDiagrams() {
        return getChildren().stream().filter(Diagram.class::isInstance).map(Diagram.class::cast).toList();
    }

    private int depth() {
        return getParent() instanceof PackageNode above ? above.depth() + 1 : 1;
    }

    private int height() {
        return 1 + getChildren().stream()
                .mapToInt(c -> c instanceof PackageNode below ? below.height() : 0).max().orElse(0);
    }
}
