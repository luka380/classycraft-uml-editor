package io.github.luka380.classycraft.repository;

import java.util.Set;
import javax.lang.model.SourceVersion;

/** Rules for every name and text the user can enter or a file can contain. */
public final class Names {

    /** Not keywords, but Java does not allow them as type names, or they would hide the JDK's packages. */
    private static final Set<String> RESERVED_TYPE_NAMES =
            Set.of("var", "record", "yield", "sealed", "permits", "java", "javax");

    private Names() {
    }

    /** A name of a project, package or diagram: any printable text. */
    public static String requireName(String name) {
        String trimmed = name == null ? "" : name.strip();
        if (trimmed.isEmpty()) {
            throw new ValidationException("The name cannot be empty.");
        }
        return requireText(trimmed, "name", Limits.NAME_LENGTH);
    }

    /** A name that ends up in Java code: a class, a member or a parameter. */
    public static String requireIdentifier(String name, String what) {
        String trimmed = name == null ? "" : name.strip();
        if (trimmed.isEmpty()) {
            throw new ValidationException("The " + what + " name cannot be empty.");
        }
        requireText(trimmed, what + " name", Limits.NAME_LENGTH);
        if (!SourceVersion.isIdentifier(trimmed) || SourceVersion.isKeyword(trimmed, SourceVersion.RELEASE_21)
                || trimmed.codePoints().anyMatch(Character::isIdentifierIgnorable)) {
            throw new ValidationException("\"" + trimmed + "\" is not a valid Java name for a " + what + ".");
        }
        return trimmed;
    }

    public static String requireTypeName(String name, String what) {
        String identifier = requireIdentifier(name, what);
        if (RESERVED_TYPE_NAMES.contains(identifier)) {
            throw new ValidationException("Java does not allow \"" + identifier + "\" as the name of a " + what + ".");
        }
        return identifier;
    }

    /** Free text such as a description. Line breaks are allowed, other control characters are not. */
    public static String requireDescription(String text) {
        String value = text == null ? "" : text.strip().replace("\r\n", "\n").replace('\r', '\n');
        requireText(value.replace("\n", "").replace("\t", ""), "description", Limits.DESCRIPTION_LENGTH);
        return value;
    }

    public static String requireText(String text, String what, int maximum) {
        if (text.length() > maximum) {
            throw new ValidationException("The " + what + " is longer than " + maximum + " characters.");
        }
        if (text.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationException("The " + what + " contains characters that cannot be shown.");
        }
        return text;
    }
}
