package io.github.luka380.classycraft.repository.factory;

import io.github.luka380.classycraft.repository.Diagram;

/** Makes diagrams. */
public class DiagramFactory extends NodeFactory {

    public DiagramFactory() {
        super("diagram1");
    }

    @Override
    public Diagram createNode(String name) {
        return new Diagram(name);
    }
}
