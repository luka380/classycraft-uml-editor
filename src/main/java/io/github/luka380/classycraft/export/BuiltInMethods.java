package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** The methods every class gets from {@code Object}, and every enum from {@code Enum}. */
final class BuiltInMethods {

    private static final JavaType OBJECT = JavaType.of("java.lang.Object");
    private static final JavaType STRING = JavaType.of("java.lang.String");
    private static final JavaType CLASS = JavaType.of("java.lang.Class");
    private static final JavaType INT = JavaType.of("int");
    private static final JavaType LONG = JavaType.of("long");
    private static final JavaType BOOLEAN = JavaType.of("boolean");

    private static final Set<String> FINAL_IN_OBJECT =
            Set.of("getClass()", "notify()", "notifyAll()", "wait()", "wait(long)", "wait(long, int)");
    private static final Set<String> OPEN_IN_ENUM = Set.of("toString()");

    private BuiltInMethods() {
    }

    /** @param ownName the full name of the class that gets the methods */
    static List<Signature> of(InterclassType type, String ownName) {
        boolean isEnum = type == InterclassType.ENUM;
        List<Signature> all = new ArrayList<>(List.of(
                method(Visibility.PUBLIC, isEnum, BOOLEAN, "equals", OBJECT),
                method(Visibility.PUBLIC, isEnum, INT, "hashCode"),
                method(Visibility.PUBLIC, isEnum, STRING, "toString"),
                method(Visibility.PUBLIC, isEnum, CLASS, "getClass"),
                method(Visibility.PUBLIC, isEnum, JavaType.VOID, "notify"),
                method(Visibility.PUBLIC, isEnum, JavaType.VOID, "notifyAll"),
                method(Visibility.PUBLIC, isEnum, JavaType.VOID, "wait"),
                method(Visibility.PUBLIC, isEnum, JavaType.VOID, "wait", LONG),
                method(Visibility.PUBLIC, isEnum, JavaType.VOID, "wait", LONG, INT)));
        if (type == InterclassType.INTERFACE) {
            return all;
        }
        all.add(method(Visibility.PROTECTED, isEnum, OBJECT, "clone"));
        all.add(method(Visibility.PROTECTED, isEnum, JavaType.VOID, "finalize"));
        if (isEnum) {
            all.add(method(Visibility.PUBLIC, true, STRING, "name"));
            all.add(method(Visibility.PUBLIC, true, INT, "ordinal"));
            all.add(method(Visibility.PUBLIC, true, CLASS, "getDeclaringClass"));
            all.add(method(Visibility.PUBLIC, true, JavaType.of("java.util.Optional"), "describeConstable"));
            all.add(new Signature(null, Visibility.PUBLIC, MethodKind.DEFAULT, "compareTo", INT,
                    List.of(JavaType.of(ownName)), List.of("other"),
                    Set.of("compareTo(java.lang.Enum)", "compareTo(java.lang.Object)")));
            all.add(new Signature(null, Visibility.PUBLIC, MethodKind.STATIC, "values", OBJECT, List.of(),
                    List.of(), Set.of("values()")));
            all.add(new Signature(null, Visibility.PUBLIC, MethodKind.STATIC, "valueOf", OBJECT, List.of(STRING),
                    List.of("name"), Set.of("valueOf(java.lang.String)")));
        }
        return all;
    }

    /** Built-in methods belong to no class of the diagram. Those of an enum are marked as default. */
    private static Signature method(Visibility visibility, boolean inEnum, JavaType returnType, String name,
                                    JavaType... parameters) {
        List<JavaType> types = List.of(parameters);
        return new Signature(null, visibility, inEnum ? MethodKind.DEFAULT : MethodKind.NORMAL, name, returnType,
                types, types.stream().map(t -> "value" + types.indexOf(t)).toList(),
                Set.of(Signature.eraseKey(name, types)));
    }

    static boolean isFinal(Signature signature) {
        if (signature.declaredIn() != null) {
            return false;
        }
        return signature.kind() == MethodKind.NORMAL ? FINAL_IN_OBJECT.contains(signature.key())
                : !OPEN_IN_ENUM.contains(signature.key());
    }

    static String ownerName(Signature signature) {
        if (signature.declaredIn() != null) {
            return signature.declaredIn().getName();
        }
        return signature.kind() == MethodKind.NORMAL ? "Object" : "Enum";
    }
}
