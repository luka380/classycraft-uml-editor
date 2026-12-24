package io.github.luka380.classycraft.repository;

/**
 * Upper bounds of the model. They are generous for people and stop a hostile file from exhausting
 * memory. The model enforces them itself, so a project that can be made can also be opened again.
 */
public final class Limits {

    public static final int NAME_LENGTH = 100;
    public static final int DESCRIPTION_LENGTH = 2000;
    public static final int TYPE_LENGTH = 200;
    public static final int CHILDREN = 2000;
    public static final int PACKAGE_DEPTH = 20;
    public static final int MEMBERS = 200;
    public static final int PARAMETERS = 30;
    public static final int TYPE_PARAMETERS = 5;
    public static final int COORDINATE = 20_000;
    public static final int SIZE = 5_000;

    private Limits() {
    }

    /** Fails with a readable message when a collection has grown past its limit. */
    public static void requireAtMost(int count, int limit, String what) {
        if (count > limit) {
            throw new ValidationException("Too many " + what + ": the limit is " + limit + ".");
        }
    }
}
