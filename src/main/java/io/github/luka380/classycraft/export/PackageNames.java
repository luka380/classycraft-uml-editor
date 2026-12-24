package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.ClassyNode;
import io.github.luka380.classycraft.repository.ClassyNodeComposite;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.PackageNode;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Interclass;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.lang.model.SourceVersion;

/** Gives every diagram of a project its own Java package, made from the names in the tree. */
public final class PackageNames {

    private final Map<Diagram, String> names = new LinkedHashMap<>();
    private final Set<String> classNames = new HashSet<>();

    public PackageNames(Project project) {
        project.stream().filter(Interclass.class::isInstance).map(Interclass.class::cast).forEach(i -> {
            classNames.add(i.getName());
            classNames.addAll(i.getTypeParameters());
        });
        visit(project, "");
    }

    public Map<Diagram, String> asMap() {
        return names;
    }

    private void visit(ClassyNodeComposite parent, String prefix) {
        Set<String> used = new HashSet<>();
        for (ClassyNode child : parent.getChildren()) {
            String part = toPackagePart(child.getName());
            // A class with the name of a package, or a package of Java itself, would confuse the compiler.
            while (used.contains(part) || classNames.contains(part) || JdkTypes.packageExists(prefix + part)
                    || prefix.isEmpty() && part.equals("java")) {
                part += "_";
            }
            used.add(part);
            if (child instanceof Diagram diagram) {
                names.put(diagram, prefix + part);
            } else {
                visit((PackageNode) child, prefix + part + ".");
            }
        }
    }

    /** "Order Management 2" becomes {@code order_management_2}. */
    static String toPackagePart(String name) {
        StringBuilder part = new StringBuilder();
        name.toLowerCase(Locale.ROOT).codePoints()
                .map(c -> Character.isJavaIdentifierPart(c) && !Character.isIdentifierIgnorable(c) ? c : '_')
                .forEach(part::appendCodePoint);
        if (!Character.isJavaIdentifierStart(part.codePointAt(0))) {
            part.insert(0, '_');
        }
        return SourceVersion.isName(part) && !part.toString().equals("_") ? part.toString() : part + "_";
    }
}
