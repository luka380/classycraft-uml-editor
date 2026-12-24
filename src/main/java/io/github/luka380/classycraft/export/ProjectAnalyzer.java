package io.github.luka380.classycraft.export;

import io.github.luka380.classycraft.export.ClassModel.Body;
import io.github.luka380.classycraft.export.ClassModel.ConstructorModel;
import io.github.luka380.classycraft.export.ClassModel.Field;
import io.github.luka380.classycraft.export.ClassModel.MethodModel;
import io.github.luka380.classycraft.export.ClassModel.Supertype;
import io.github.luka380.classycraft.repository.Diagram;
import io.github.luka380.classycraft.repository.Project;
import io.github.luka380.classycraft.repository.element.Association;
import io.github.luka380.classycraft.repository.element.Attribute;
import io.github.luka380.classycraft.repository.element.Connection;
import io.github.luka380.classycraft.repository.element.Constructor;
import io.github.luka380.classycraft.repository.element.Dependency;
import io.github.luka380.classycraft.repository.element.Generalization;
import io.github.luka380.classycraft.repository.element.Interclass;
import io.github.luka380.classycraft.repository.element.InterclassType;
import io.github.luka380.classycraft.repository.element.JavaType;
import io.github.luka380.classycraft.repository.element.Method;
import io.github.luka380.classycraft.repository.element.MethodKind;
import io.github.luka380.classycraft.repository.element.Multiplicity;
import io.github.luka380.classycraft.repository.element.Parameter;
import io.github.luka380.classycraft.repository.element.UmlClass;
import io.github.luka380.classycraft.repository.element.UmlInterface;
import io.github.luka380.classycraft.repository.element.Visibility;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Works out what each class of a project inherits, which methods it still has to write, and
 * whether Java would accept the result. Problems are collected, so the user sees all of them at once.
 */
final class ProjectAnalyzer {

    private static final int MAX_METHODS = 2000;

    private final TypeResolver resolver;
    private final Map<Interclass, ClassModel> models = new HashMap<>();
    private final Map<Interclass, Map<Interclass, JavaType>> ancestors = new HashMap<>();
    private final Map<Interclass, List<Connection>> outgoing;
    private final Set<String> problems = new LinkedHashSet<>();

    ProjectAnalyzer(TypeResolver resolver, Project project) {
        this.resolver = resolver;
        this.outgoing = project.stream().filter(Connection.class::isInstance).map(Connection.class::cast)
                .collect(Collectors.groupingBy(Connection::getFrom));
    }

    /** All classes of the project, every parent before its children. */
    static List<Interclass> parentsFirst(Project project) {
        Set<Interclass> sorted = new LinkedHashSet<>();
        project.stream().filter(Diagram.class::isInstance).map(Diagram.class::cast).forEach(diagram -> {
            Map<Interclass, List<Interclass>> children = new HashMap<>();
            Map<Interclass, Integer> openParents = new HashMap<>();
            for (Connection connection : diagram.getConnections()) {
                if (connection instanceof Generalization) {
                    children.computeIfAbsent(connection.getTo(), k -> new ArrayList<>()).add(connection.getFrom());
                    openParents.merge(connection.getFrom(), 1, Integer::sum);
                }
            }
            Deque<Interclass> ready = new ArrayDeque<>(diagram.getInterclasses().stream()
                    .filter(i -> !openParents.containsKey(i)).toList());
            while (!ready.isEmpty()) {
                Interclass next = ready.remove();
                sorted.add(next);
                for (Interclass child : children.getOrDefault(next, List.of())) {
                    if (openParents.merge(child, -1, Integer::sum) == 0) {
                        ready.add(child);
                    }
                }
            }
        });
        return List.copyOf(sorted);
    }

    List<String> getProblems() {
        return List.copyOf(problems);
    }

    /** Must be called for the parents of a class first; see {@link #parentsFirst}. */
    ClassModel analyze(Interclass source) {
        ClassModel known = models.get(source);
        if (known != null) {
            return known;
        }
        Supertype superclass = null;
        List<Supertype> interfaces = new ArrayList<>();
        List<Field> fields = new ArrayList<>();
        List<String> uses = new ArrayList<>();
        if (source instanceof UmlClass umlClass) {
            for (Attribute attribute : umlClass.getAttributes()) {
                fields.add(new Field(attribute.getVisibility(), attribute.isStatic(),
                        resolve(attribute.getType(), source, attribute.isStatic(), attribute.getName()),
                        attribute.getName()));
            }
        }
        for (Connection connection : outgoing(source)) {
            switch (connection) {
                case Generalization generalization -> {
                    Supertype parent = toSupertype(generalization);
                    if (parent.target().getType() == InterclassType.CLASS) {
                        superclass = parent;
                    } else {
                        interfaces.add(parent);
                    }
                }
                case Association association -> fields.add(toField(association));
                case Dependency dependency -> uses.add(dependency.getTo().getName());
                default -> throw new IllegalStateException("Unknown connection " + connection.getKind());
            }
        }
        ancestorsOf(source);
        MethodCollector collector = new MethodCollector(source, superclass, interfaces);
        List<ConstructorModel> constructors =
                source instanceof UmlClass umlClass ? toConstructors(umlClass, superclass) : List.of();
        ClassModel model = new ClassModel(source, superclass, interfaces, fields, constructors,
                collector.written, collector.members, uses);
        models.put(source, model);
        return model;
    }

    private void report(Interclass where, String problem) {
        problems.add(where.getName() + " (diagram " + where.getDiagram().getName() + "): " + problem + ".");
    }

    private JavaType resolve(JavaType type, Interclass user, boolean isStatic, String member) {
        try {
            return resolver.resolve(type, user, isStatic);
        } catch (TypeResolver.UnknownTypeException e) {
            report(user, "in " + member + ", " + e.getMessage());
            return JavaType.of("java.lang.Object");
        }
    }

    private Supertype toSupertype(Connection connection) {
        Interclass target = connection.getTo();
        JavaType type = toTargetType(connection);
        return new Supertype(target, type, type.arguments().isEmpty() && !target.getTypeParameters().isEmpty());
    }

    private JavaType toTargetType(Connection connection) {
        List<JavaType> arguments = connection.getTypeArguments().stream()
                .map(a -> resolve(a, connection.getFrom(), false, "the connection to " + connection.getTo().getName()))
                .toList();
        return JavaType.of(resolver.fullNameOf(connection.getTo())).withArguments(arguments);
    }

    private Field toField(Association association) {
        JavaType target = toTargetType(association);
        JavaType type = association.getMultiplicity() == Multiplicity.MANY
                ? JavaType.of("java.util.List").withArguments(List.of(target)) : target;
        return new Field(association.getAttributeVisibility(), false, type, association.getAttributeName());
    }

    /**
     * All parents near and far, with their type arguments as this class sees them. Java forbids
     * inheriting one generic type twice with different type arguments.
     */
    private Map<Interclass, JavaType> ancestorsOf(Interclass source) {
        Map<Interclass, JavaType> known = ancestors.get(source);
        if (known != null) {
            return known;
        }
        Map<Interclass, JavaType> result = new LinkedHashMap<>();
        for (Connection connection : outgoing(source)) {
            if (!(connection instanceof Generalization)) {
                continue;
            }
            Supertype parent = toSupertype(connection);
            Map<Interclass, JavaType> added = new LinkedHashMap<>();
            added.put(parent.target(), parent.type());
            ancestorsOf(parent.target()).forEach((ancestor, type) -> added.put(ancestor, seenFrom(parent, type)));
            added.forEach((ancestor, type) -> {
                JavaType before = result.putIfAbsent(ancestor, type);
                if (before != null && !before.equals(type)) {
                    report(source, "it inherits " + ancestor.getName() + " twice with different type arguments");
                }
            });
        }
        ancestors.put(source, result);
        return result;
    }

    private List<Connection> outgoing(Interclass source) {
        return outgoing.getOrDefault(source, List.of());
    }

    private static Map<String, JavaType> argumentsOf(Supertype parent) {
        Map<String, JavaType> values = new HashMap<>();
        List<String> parameters = parent.target().getTypeParameters();
        for (int i = 0; i < parent.type().arguments().size(); i++) {
            values.put(parameters.get(i), parent.type().arguments().get(i));
        }
        return values;
    }

    private static JavaType seenFrom(Supertype parent, JavaType type) {
        return parent.raw() ? Signature.erase(type) : type.substitute(argumentsOf(parent));
    }

    // ---- constructors ----

    /** The own constructors, or the ones a class needs because its parent cannot be made without arguments. */
    private List<ConstructorModel> toConstructors(UmlClass source, Supertype superclass) {
        List<List<JavaType>> superChoices = superclass == null ? List.of(List.of()) : superConstructors(superclass);
        if (superChoices.isEmpty()) {
            report(source, "it cannot extend " + superclass.target().getName()
                    + ", because no constructor of that class can be called");
            return List.of();
        }
        Set<String> seen = new HashSet<>();
        List<JavaType> call = superChoices.getFirst();
        List<ConstructorModel> constructors = new ArrayList<>();
        for (Constructor constructor : source.getConstructors()) {
            constructors.add(new ConstructorModel(constructor.getVisibility(),
                    constructor.getParameters().stream()
                            .map(p -> resolve(p.type(), source, false, "a constructor")).toList(),
                    constructor.getParameters().stream().map(Parameter::name).toList(),
                    call.isEmpty() ? null : call, false));
        }
        for (ConstructorModel constructor : constructors) {
            if (!seen.add(Signature.eraseKey("", constructor.parameterTypes()))) {
                report(source, "it has two constructors with the same parameter types");
            }
        }
        if (constructors.isEmpty() && !call.isEmpty()) {
            ConstructorModel parent = analyze(superclass.target()).constructors().stream()
                    .filter(c -> c.parameterTypes().stream().map(t -> seenFrom(superclass, t)).toList().equals(call))
                    .findFirst().orElseThrow();
            constructors.add(new ConstructorModel(parent.visibility(), call, parent.parameterNames(), call, true));
        }
        return constructors;
    }

    /** The parameter lists of the parent's constructors that can be called, shortest first. */
    private List<List<JavaType>> superConstructors(Supertype superclass) {
        List<ConstructorModel> declared = analyze(superclass.target()).constructors();
        if (declared.isEmpty()) {
            return List.of(List.of());
        }
        List<List<JavaType>> all = declared.stream().filter(c -> c.visibility() != Visibility.PRIVATE)
                .map(c -> c.parameterTypes().stream().map(t -> seenFrom(superclass, t)).toList()).toList();
        // Two constructors can become equal through type arguments; a call would then be ambiguous.
        return all.stream().filter(types -> all.stream().filter(types::equals).count() == 1)
                .sorted(Comparator.comparing(List::size)).toList();
    }

    // ---- return types ----

    private boolean canReplace(JavaType own, JavaType inherited) {
        if (own.equals(inherited)) {
            return true;
        }
        if (own.isBuiltIn() || inherited.isBuiltIn()) {
            return false;
        }
        if (inherited.equals(JavaType.of("java.lang.Object"))) {
            return true;
        }
        if (own.dimensions() != inherited.dimensions()) {
            return false;
        }
        if (own.dimensions() > 0) {
            return canReplace(withoutArray(own), withoutArray(inherited));
        }
        if (inherited.name().contains(".") && own.equals(Signature.erase(inherited))) {
            return true;
        }
        Optional<Interclass> ownClass = resolver.find(own.name());
        Optional<Interclass> target = resolver.find(inherited.name());
        if (ownClass.isPresent() && target.isPresent()) {
            return isSubtype(own, ownClass.get(), inherited, target.get());
        }
        return JdkTypes.isSubclass(own.name(), inherited.name())
                && (inherited.arguments().isEmpty() || inherited.arguments().equals(own.arguments()));
    }

    private static JavaType withoutArray(JavaType type) {
        return new JavaType(type.wildcard(), type.name(), type.arguments(), 0);
    }

    private boolean isSubtype(JavaType own, Interclass ownClass, JavaType wanted, Interclass wantedClass) {
        if (ownClass == wantedClass) {
            return wanted.arguments().isEmpty();
        }
        JavaType seen = ancestorsOf(ownClass).get(wantedClass);
        if (seen == null) {
            return false;
        }
        boolean raw = own.arguments().isEmpty() && !ownClass.getTypeParameters().isEmpty();
        JavaType actual = raw ? Signature.erase(seen)
                : seen.substitute(argumentsOf(new Supertype(ownClass, own, false)));
        return wanted.arguments().isEmpty() || actual.arguments().isEmpty() || actual.equals(wanted);
    }

    // ---- methods ----

    /** Collects the methods of one class: its own, the inherited ones and those it still has to write. */
    private final class MethodCollector {

        private final Interclass source;
        private final Map<String, Signature> members = new LinkedHashMap<>();
        private final List<MethodModel> written = new ArrayList<>();
        private final Map<String, Signature> fromClass = new LinkedHashMap<>();
        private final Map<String, List<Signature>> fromInterfaces = new LinkedHashMap<>();

        MethodCollector(Interclass source, Supertype superclass, List<Supertype> interfaces) {
            this.source = source;
            if (superclass != null) {
                inherit(superclass, fromClass);
            } else {
                BuiltInMethods.of(source.getType(), resolver.fullNameOf(source))
                        .forEach(s -> fromClass.put(s.key(), s));
            }
            for (Supertype parent : interfaces) {
                Map<String, Signature> inherited = new LinkedHashMap<>();
                inherit(parent, inherited);
                inherited.forEach((key, s) -> addDistinct(fromInterfaces.computeIfAbsent(key,
                        k -> new ArrayList<>()), s));
            }
            addOwnMethods();
            addMissingMethods();
            fromClass.forEach(members::putIfAbsent);
            fromInterfaces.forEach((key, list) -> members.putIfAbsent(key, list.getFirst()));
            checkClashes();
        }

        private void inherit(Supertype parent, Map<String, Signature> target) {
            Map<String, JavaType> values = argumentsOf(parent);
            boolean isInterface = parent.target().getType() == InterclassType.INTERFACE;
            for (Signature member : analyze(parent.target()).members().values()) {
                boolean staysInInterface = isInterface && (member.isStatic() || member.declaredIn() == null);
                if (member.visibility() == Visibility.PRIVATE || staysInInterface) {
                    continue;
                }
                Signature seen = parent.raw() ? member.toRaw() : member.substitute(values);
                Signature before = target.put(seen.key(), seen);
                if (before != null) {
                    report(source, "the type arguments of " + parent.target().getName() + " make two methods "
                            + seen.name() + " look the same");
                }
            }
        }

        /** The same method can arrive on two ways, for example from a common parent interface. */
        private void addDistinct(List<Signature> list, Signature added) {
            if (list.stream().noneMatch(s -> s.declaredIn() == added.declaredIn()
                    && s.returnType().equals(added.returnType()))) {
                list.add(added);
            }
        }

        private void addOwnMethods() {
            List<Method> methods = switch (source) {
                case UmlClass umlClass -> umlClass.getMethods();
                case UmlInterface umlInterface -> umlInterface.getMethods();
                default -> List.of();
            };
            for (Method method : methods) {
                Signature own = toSignature(method);
                List<Signature> overridden = inheritedWith(own.key());
                overridden.forEach(inherited -> checkOverride(own, inherited));
                boolean overrides = !own.isStatic() && !overridden.isEmpty();
                Body body = own.isAbstract() ? Body.NONE : Body.DEFAULT_VALUE;
                Signature complete = own.withErasuresOf(overridden.stream());
                if (members.put(own.key(), complete) != null) {
                    report(source, "it has two methods " + own.key());
                }
                written.add(new MethodModel(complete, overrides, body));
            }
        }

        private Signature toSignature(Method method) {
            String where = "method " + method.getName();
            List<JavaType> types = method.getParameters().stream()
                    .map(p -> resolve(p.type(), source, method.isStatic(), where)).toList();
            return new Signature(source, method.getVisibility(), method.getKind(), method.getName(),
                    resolve(method.getReturnType(), source, method.isStatic(), where), types,
                    method.getParameters().stream().map(Parameter::name).toList(),
                    Set.of(Signature.eraseKey(method.getName(), types)));
        }

        private List<Signature> inheritedWith(String key) {
            List<Signature> found = new ArrayList<>(fromInterfaces.getOrDefault(key, List.of()));
            if (fromClass.containsKey(key)) {
                found.addFirst(fromClass.get(key));
            }
            return found;
        }

        private void checkOverride(Signature own, Signature inherited) {
            String parent = BuiltInMethods.ownerName(inherited);
            if (BuiltInMethods.isFinal(inherited)) {
                report(source, "the method " + own.name() + " cannot replace the one of " + parent);
            } else if (inherited.declaredIn() == null && source.getType() == InterclassType.INTERFACE
                    && own.kind() != MethodKind.ABSTRACT) {
                report(source, "an interface cannot give a body to the method " + own.name() + " of " + parent);
            } else if (own.isStatic() != inherited.isStatic()) {
                report(source, "the method " + own.name() + " must be static in both places, here and in "
                        + parent + ", or in neither");
            } else if (!own.visibility().isAtLeast(inherited.visibility())) {
                report(source, "the method " + own.name() + " must be " + inherited.visibility()
                        + ", as it is in " + parent);
            } else if (!canReplace(own.returnType(), inherited.returnType())) {
                report(source, "the return type of " + own.name() + " does not match the one in " + parent);
            }
        }

        private void addMissingMethods() {
            for (Map.Entry<String, List<Signature>> entry : fromInterfaces.entrySet()) {
                if (!members.containsKey(entry.getKey())) {
                    addMissing(entry.getKey(), entry.getValue(), fromClass.get(entry.getKey()));
                }
            }
            for (Signature inherited : fromClass.values()) {
                if (inherited.isAbstract() && !members.containsKey(inherited.key())) {
                    addStub(List.of(inherited), Body.DEFAULT_VALUE);
                }
            }
        }

        private void addMissing(String key, List<Signature> required, Signature existing) {
            if (existing != null && !existing.isAbstract()) {
                useExisting(key, required, existing);
                return;
            }
            List<Signature> all = new ArrayList<>(required);
            if (existing != null) {
                all.addFirst(existing);
            }
            if (all.size() > 1 || all.getFirst().isAbstract()) {
                addStub(all, Body.DEFAULT_VALUE);
            }
        }

        /** The parent class already has the method that an interface asks for. */
        private void useExisting(String key, List<Signature> required, Signature existing) {
            String parent = BuiltInMethods.ownerName(existing);
            if (existing.isStatic()
                    || required.stream().anyMatch(r -> !canReplace(existing.returnType(), r.returnType()))) {
                report(source, "the method " + existing.name() + " of " + parent
                        + " does not fit the one in " + BuiltInMethods.ownerName(required.getFirst()));
            } else if (existing.visibility() != Visibility.PUBLIC) {
                if (BuiltInMethods.isFinal(existing)) {
                    report(source, "the method " + existing.name() + " of " + parent + " cannot be made public");
                    return;
                }
                List<Signature> all = new ArrayList<>(required);
                all.addFirst(existing);
                addStub(all, existing.declaredIn() == null ? Body.DEFAULT_VALUE : Body.CALL_SUPER);
            } else {
                members.put(key, existing.withErasuresOf(required.stream()));
            }
        }

        private void addStub(List<Signature> inherited, Body body) {
            Signature model = inherited.stream()
                    .filter(s -> inherited.stream().allMatch(o -> canReplace(s.returnType(), o.returnType())))
                    .findFirst().orElse(null);
            if (model == null) {
                report(source, "it inherits the method " + inherited.getFirst().name()
                        + " with return types that do not fit together");
                return;
            }
            Visibility visibility = inherited.stream().map(Signature::visibility)
                    .min(Comparator.naturalOrder()).orElseThrow();
            boolean stayAbstract = body == Body.DEFAULT_VALUE && (source.getType() == InterclassType.INTERFACE
                    || source instanceof UmlClass umlClass && umlClass.isAbstractClass());
            Signature stub = new Signature(source, visibility, stayAbstract ? MethodKind.ABSTRACT : MethodKind.NORMAL,
                    model.name(), model.returnType(), model.parameterTypes(), model.parameterNames(),
                    Set.of(Signature.eraseKey(model.name(), model.parameterTypes())))
                    .withErasuresOf(inherited.stream());
            members.put(stub.key(), stub);
            written.add(new MethodModel(stub, true, stayAbstract ? Body.NONE : body));
        }

        private void checkClashes() {
            Map<String, Signature> byErasure = new HashMap<>();
            Set<String> reported = new HashSet<>();
            for (Signature member : members.values()) {
                for (String erasure : member.erasures()) {
                    Signature other = byErasure.putIfAbsent(erasure, member);
                    if (other != null && other != member && reported.add(member.name())) {
                        report(source, "it has two methods " + member.name()
                                + " that Java cannot tell apart, because it ignores type arguments");
                    }
                }
            }
            if (members.size() > MAX_METHODS) {
                throw new TooLargeException(source.getName() + " inherits more than " + MAX_METHODS + " methods.");
            }
        }
    }

    /** Stops the export of a diagram that would fill the disk with inherited methods. */
    static final class TooLargeException extends RuntimeException {

        TooLargeException(String message) {
            super(message);
        }
    }
}
