package ClassyCrafT.gui.swing.controller.Serializers;

import ClassyCrafT.gui.swing.model.DiagramElements.Enum;
import ClassyCrafT.gui.swing.model.DiagramElements.*;
import ClassyCrafT.gui.swing.model.DiagramElements.Enums.AccessModifiers;
import ClassyCrafT.gui.swing.model.Project_Explorer.CDiagram;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNode;
import ClassyCrafT.gui.swing.model.Project_Explorer.CTreeNodeComposite;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class ToJavaClassSerializer {
    public String packageName = "";

    public void generateJavaClass(File saveLocation, String className, String classContent) {
        String fullClassName = className;
        String javaFileName = fullClassName + ".java";

        File javaFile = new File(saveLocation, javaFileName);
        try {
            javaFile.createNewFile();
            FileWriter fileWriter = new FileWriter(javaFile);
            fileWriter.write(classContent);
            fileWriter.close();
        } catch (IOException e) {
            System.err.println("Couldn't generate Java class: " + e.getMessage());
        }
    }

    public void folderitize(CTreeNode node, File saveLocation) throws Exception {
        if (!(node instanceof CTreeNodeComposite))
            return;

        File parentFolder = new File(saveLocation.getAbsolutePath() + "/" + node.getName());
        if (!createFolder(parentFolder)) {
            deleteFolders(parentFolder);
            if (!createFolder(parentFolder))
                return;
        }

        if (node instanceof CDiagram) {
            packageName = node.getName();
            javatize(((CTreeNodeComposite) node).children, parentFolder);
            return;
        }

        for (CTreeNode child : ((CTreeNodeComposite) node).children) {
            folderitize(child, parentFolder);
        }
    }

    public void deleteFolders(File folder) {
        List<File> hiddenFiles = new ArrayList<>();

        if (folder != null && folder.isDirectory() && folder.listFiles() != null)
            for (File file : folder.listFiles()) {
                if (!file.isHidden())
                    deleteFolders(file);
                else
                    hiddenFiles.add(file);
            }

        for (File hiddenFile : hiddenFiles) {
            hiddenFile.delete();
        }

        folder.delete();
    }

    public boolean createFolder(File fileToSave) {
        if (!fileToSave.mkdir()) {
            return fileToSave.delete() && fileToSave.mkdir();
        }
        return true;
    }

    public void javatize(List<CTreeNode> elements, File saveLocation) throws Exception {
        Graph graph = new Graph();

        Set<Connection> connections = new HashSet<>();

        for (CTreeNode element : elements) {
            if (!(element instanceof Connection)) {
                graph.new GraphNode((DiagramElement) element);
            } else {
                Connection connection = (Connection) element;
                connections.add(connection);
            }
        }

        for (Graph.GraphNode startPoint : graph.allGraphs)
            for (Connection connection : connections)
                if (connection.from == startPoint.node) {
                    Graph.GraphNode foundNode = graph.find(connection.to).orElseThrow();
                    startPoint.connect(foundNode, connection.attribute);
                }

        for (Graph.GraphNode allGraph : graph.allGraphs) {
            generateJavaClass(saveLocation, allGraph.node.getName(), stringitize(allGraph));
        }
    }

    public String stringitize(Graph.GraphNode node) {
        InterClass treeNode = node.node;

        StringBuilder body = new StringBuilder();

        body.append("package ").append(packageName).append("\n\n");

        if (treeNode.getVisibility().equals(AccessModifiers.DEFAULT))
            body.append("public").append(" ");
        else
            body.append(treeNode.getVisibility().name().toLowerCase()).append(" ");

        if (treeNode instanceof Klasa)
            body.append("class ");
        if (treeNode instanceof Enum)
            body.append("enum ");
        if (treeNode instanceof Interfejs)
            body.append("interface ");

        body.append(treeNode.getName()).append(" ");

        if (node.extendedBy != null)
            body.append("extends ").append(node.extendedBy).append(" ");

        if (!node.implementedFrom.isEmpty()) {
            body.append("implements ");
            body.append(String.join(", ", node.implementedFrom));
        }

        body.append(" {\n");

        for (Atribut attribute : node.attributes) {
            body.append(attribute.getModifier().equals(AccessModifiers.DEFAULT) ? "" : attribute.getModifier().name().toLowerCase());
            if (attribute.isStatic())
                body.append("static ");

            body.append(attribute).append(";").append("\n\t");
        }

        for (Metod method : node.methods) {
            if (treeNode instanceof Interfejs)
                body.append(methodPrinter(method)).append(";");
            else
                body.append(methodPrinter(method)).append("{\n\t}").append("\n\t");
        }

        if (!(treeNode instanceof Interfejs)) {
            for (Metod method : node.methodsForImplementation) {
                body.append("\n\t@Override");
                body.append(methodPrinter(method));
            }
        }

        body.append("\n }");

        return body.toString();
    }

    private String methodPrinter(Metod method) {
        StringBuilder body = new StringBuilder();
        body.append("\n\t").append(method.getModifier().equals(AccessModifiers.DEFAULT) ? "" : method.getModifier().name().toLowerCase());

        if (method.getOtherModifierInt() != Metod.NO)
            body.append(" ").append(method.getOtherModifier());

        body.append(" ").append(method.getReturnType()).append(" ").append(method.getMethodName()).append(" (");

        for (Atribut at : method.getListOfAttributes()) {
            body.append(" ").append(at.getType()).
                    append(" ").append(at.getName()).
                    append(", ");
        }

        body.delete(body.length() - 2, body.length() - 1);
        body.append(")");
        return body.toString();
    }

    public class Graph {
        private final Set<GraphNode> allGraphs = new HashSet<>();
        public Graph.GraphNode root = new GraphNode(null);

        public Optional<GraphNode> find(CTreeNode node) {
            return allGraphs.stream().filter((g) -> g.node.equals(node)).findAny();
        }

        public class GraphNode {
            public Set<GraphNode> relationships = new HashSet<>();
            public String extendedBy;
            public Set<String> implementedFrom = new HashSet<>();
            public Set<Metod> methodsForImplementation = new HashSet<>();
            public Set<Metod> methods = new HashSet<>();
            public Set<Atribut> attributes = new HashSet<>();

            public InterClass node;

            public GraphNode(DiagramElement node) {
                this.node = (InterClass) node;

                if (node == null)
                    return;

                if (node instanceof Klasa) {
                    Klasa klasa = (Klasa) node;
                    attributes.addAll(klasa.getClassContents().stream().filter(o -> o instanceof Atribut).map(o -> (Atribut) o).collect(Collectors.toList()));
                    methods.addAll(klasa.getClassContents().stream().filter(o -> o instanceof Metod).map(o -> (Metod) o).collect(Collectors.toList()));
                } else if (node instanceof Interfejs) {
                    Interfejs interfejs = (Interfejs) node;
                    methods.addAll(interfejs.getListOfMethods());
                    methodsForImplementation.addAll(interfejs.getListOfMethods().stream().filter(m -> m.getOtherModifierInt() != Metod.DEFAULT).collect(Collectors.toList()));
                }

                allGraphs.add(this);
                root.relationships.add(this);
            }

            public void connect(GraphNode to, Atribut atribut) throws Exception {
                to.relationships.add(this);
                root.relationships.remove(this);

                if (atribut != null) {
                    atribut.setType(to.node.getName());
                    attributes.add(atribut);
                    return;
                }

                if (to.node instanceof Klasa) {
                    if (extendedBy != null)
                        throw new Exception("Java language doesn't support multiple inheritance!");
                    extendedBy = to.node.getName();
                } else if (to.node instanceof Interfejs)
                    implementedFrom.add(to.node.getName());

                to.update(0);
            }

            public void update(int depth) {//Limiting repetition because no cycle detection is implemented
                if(depth> 100)
                    return;

                for (GraphNode relationship : relationships) {
                    if (relationship.node instanceof Interfejs && this.node instanceof Interfejs) {
                        relationship.methodsForImplementation.addAll(this.methodsForImplementation);
                    }
                    if ((relationship.node instanceof Klasa || relationship.node instanceof Enum) && this.node instanceof Interfejs) {
                        relationship.methods.addAll(this.methodsForImplementation);
                    }
                    relationship.update(depth + 1);
                }
            }
        }
    }
}