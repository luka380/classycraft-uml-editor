package io.github.luka380.classycraft.repository.factory;

import io.github.luka380.classycraft.repository.PackageNode;

/** Makes packages. */
public class PackageFactory extends NodeFactory {

    public PackageFactory() {
        super("package1");
    }

    @Override
    public PackageNode createNode(String name) {
        return new PackageNode(name);
    }
}
