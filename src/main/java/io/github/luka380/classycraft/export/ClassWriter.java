package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.export.ClassModel.Body;
import io.github.luka380.classycraft.export.ClassModel.ConstructorModel;
import io.github.luka380.classycraft.export.ClassModel.Field;
import io.github.luka380.classycraft.export.ClassModel.MethodModel;
import io.github.luka380.classycraft.export.ClassModel.Supertype;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlEnum;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Writes the source code of one class. */
final class ClassWriter {

    private static final String INDENT = "    ";

    private final ClassModel model;
    private final Interclass source;
    private final String packageName;
    private final TypeResolver resolver;
    private final Map<String, String> simpleNames = new HashMap<>();
    private final TreeSet<String> imports = new TreeSet<>();

    ClassWriter(ClassModel model, TypeResolver resolver) {
        this.model = model;
        this.source = model.source();
        this.resolver = resolver;
        this.packageName = resolver.packageOf(source);
    }

    SourceFile write() {
        List<String> parts = new ArrayList<>();
        if (source instanceof UmlEnum umlEnum && !(umlEnum.getValues().isEmpty() && hasNoMembers())) {
            parts.add(INDENT + String.join(",\n" + INDENT, umlEnum.getValues()) + (hasNoMembers() ? "" : ";"));
        }
        if (!model.fields().isEmpty()) {
            parts.add(model.fields().stream().map(this::field).collect(Collectors.joining("\n")));
        }
        model.constructors().forEach(c -> parts.add(constructor(c)));
        model.methods().forEach(m -> parts.add(method(m)));
        // The heading comes last, because by then all imports are known.
        String heading = heading();
        String body = parts.isEmpty() ? "" : "\n" + String.join("\n\n", parts) + "\n";
        String importLines = imports.stream().map(i -> "import " + i + ";\n").collect(Collectors.joining());
        String code = JavaExporter.FIRST_LINE + "\npackage " + packageName + ";\n\n"
                + (importLines.isEmpty() ? "" : importLines + "\n") + comment() + heading + " {\n" + body + "}\n";
        return new SourceFile(packageName, source.getName(), code);
    }

    private boolean hasNoMembers() {
        return model.fields().isEmpty() && model.methods().isEmpty();
    }

    private String heading() {
        StringBuilder heading = new StringBuilder(modifier(source.getVisibility()));
        if (source instanceof UmlClass umlClass && umlClass.isAbstractClass()) {
            heading.append("abstract ");
        }
        heading.append(source.getKind()).append(' ').append(source.getName());
        if (!source.getTypeParameters().isEmpty()) {
            heading.append('<').append(String.join(", ", source.getTypeParameters())).append('>');
        }
        if (model.superclass() != null) {
            heading.append(" extends ").append(render(model.superclass().type()));
        }
        if (!model.interfaces().isEmpty()) {
            heading.append(source.getType() == InterclassType.INTERFACE ? " extends " : " implements ")
                    .append(model.interfaces().stream().map(Supertype::type).map(this::render)
                            .collect(Collectors.joining(", ")));
        }
        return heading.toString();
    }

    private String comment() {
        List<String> lines = new ArrayList<>();
        if (!source.getDescription().isEmpty()) {
            lines.addAll(source.getDescription().lines().map(ClassWriter::escape).toList());
        }
        if (!model.uses().isEmpty()) {
            lines.add("Depends on " + String.join(", ", model.uses()) + ".");
        }
        if (lines.isEmpty()) {
            return "";
        }
        return lines.stream().map(l -> l.isBlank() ? " *\n" : " * " + l + "\n")
                .collect(Collectors.joining("", "/**\n", " */\n"));
    }

    /** Keeps a description from ending the comment, also with a unicode escape. */
    static String escape(String text) {
        return text.replace("\\", "&#92;").replace("*/", "*&#47;");
    }

    private String field(Field field) {
        return INDENT + modifier(field.visibility()) + (field.isStatic() ? "static " : "")
                + render(field.type()) + " " + field.name() + ";";
    }

    private String constructor(ConstructorModel constructor) {
        String heading = INDENT + modifier(constructor.visibility()) + source.getName()
                + parameters(constructor.parameterTypes(), constructor.parameterNames()) + " {\n";
        String call = "";
        if (constructor.passesParameters()) {
            call = INDENT + INDENT + "super(" + String.join(", ", constructor.parameterNames()) + ");\n";
        } else if (constructor.superArguments() != null) {
            call = INDENT + INDENT + "super(" + constructor.superArguments().stream().map(this::argument)
                    .collect(Collectors.joining(", ")) + ");\n";
        }
        return heading + call + INDENT + "}";
    }

    private String method(MethodModel method) {
        Signature signature = method.signature();
        StringBuilder text = new StringBuilder();
        if (method.overrides()) {
            text.append(INDENT).append('@').append(render(JavaType.of("java.lang.Override"))).append('\n');
        }
        text.append(INDENT);
        if (source.getType() == InterclassType.INTERFACE) {
            text.append(signature.isAbstract() ? "" : signature.kind() + " ");
        } else {
            text.append(modifier(signature.visibility()))
                    .append(signature.kind() == MethodKind.NORMAL ? "" : signature.kind() + " ");
        }
        text.append(render(signature.returnType())).append(' ').append(signature.name())
                .append(parameters(signature.parameterTypes(), signature.parameterNames()));
        if (method.body() == Body.NONE) {
            return text.append(';').toString();
        }
        String statement = statement(method);
        return text.append(" {\n").append(statement.isEmpty() ? "" : INDENT + INDENT + statement + "\n")
                .append(INDENT).append('}').toString();
    }

    private static String statement(MethodModel method) {
        Signature signature = method.signature();
        boolean isVoid = signature.returnType().isVoid();
        if (method.body() == Body.CALL_SUPER) {
            return (isVoid ? "" : "return ") + "super." + signature.name() + "("
                    + String.join(", ", signature.parameterNames()) + ");";
        }
        return isVoid ? "" : "return " + defaultValue(signature.returnType()) + ";";
    }

    private static String defaultValue(JavaType type) {
        if (!type.isPrimitive()) {
            return "null";
        }
        return switch (type.name()) {
            case "boolean" -> "false";
            case "char" -> "'\\0'";
            case "long" -> "0L";
            case "float" -> "0f";
            case "double" -> "0.0";
            default -> "0";
        };
    }

    /** A cast tells the compiler which of several constructors is meant. */
    private String argument(JavaType type) {
        boolean needsCast = !type.isPrimitive() || type.name().equals("byte") || type.name().equals("short");
        return (needsCast ? "(" + render(type) + ") " : "") + defaultValue(type);
    }

    private String parameters(List<JavaType> types, List<String> names) {
        return IntStream.range(0, types.size()).mapToObj(i -> render(types.get(i)) + " " + names.get(i))
                .collect(Collectors.joining(", ", "(", ")"));
    }

    private static String modifier(Visibility visibility) {
        return visibility == Visibility.PACKAGE ? "" : visibility.getKeyword() + " ";
    }

    private String render(JavaType type) {
        return type.mapNames(this::shorten).toString();
    }

    /** Uses the simple name of a class, with an import if needed, unless something else has that name. */
    private String shorten(String fullName) {
        int dot = fullName.lastIndexOf('.');
        if (dot < 0) {
            return fullName;
        }
        String simple = fullName.substring(dot + 1);
        String home = fullName.substring(0, dot);
        // Every enum inherits the nested class Enum.EnumDesc.
        if (source.getTypeParameters().contains(simple) || simple.equals("EnumDesc")) {
            return fullName;
        }
        if (!home.equals(packageName) && resolver.find(packageName + "." + simple).isPresent()) {
            return fullName;
        }
        if (!simpleNames.computeIfAbsent(simple, k -> fullName).equals(fullName)) {
            return fullName;
        }
        if (!home.equals(packageName) && !home.equals("java.lang")) {
            imports.add(fullName);
        }
        return simple;
    }
}
