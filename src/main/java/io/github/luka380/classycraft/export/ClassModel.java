package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.List;
import java.util.Map;

/** Everything that is needed to write one Java file. All types are resolved. */
record ClassModel(Interclass source, Supertype superclass, List<Supertype> interfaces, List<Field> fields,
                  List<ConstructorModel> constructors, List<MethodModel> methods,
                  Map<String, Signature> members, List<String> uses) {

    /** A parent with its type arguments. It is raw when it has type parameters that were not given. */
    record Supertype(Interclass target, JavaType type, boolean raw) {
    }

    record Field(Visibility visibility, boolean isStatic, JavaType type, String name) {
    }

    /** @param superArguments the types to pass to {@code super(...)}, or {@code null} for no call */
    record ConstructorModel(Visibility visibility, List<JavaType> parameterTypes, List<String> parameterNames,
                            List<JavaType> superArguments, boolean passesParameters) {
    }

    record MethodModel(Signature signature, boolean overrides, Body body) {
    }

    /** What stands between the braces of a method. */
    enum Body {
        NONE,
        DEFAULT_VALUE,
        CALL_SUPER
    }
}
