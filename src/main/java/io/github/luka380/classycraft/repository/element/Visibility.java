package io.github.luka380.classycraft.repository.element;

/** Who can see a class or a member. */
public enum Visibility {
    PUBLIC("+", "public"),
    PROTECTED("#", "protected"),
    PACKAGE("~", ""),
    PRIVATE("-", "private");

    private final String symbol;
    private final String keyword;

    Visibility(String symbol, String keyword) {
        this.symbol = symbol;
        this.keyword = keyword;
    }

    /** The sign that UML puts in front of the member. */
    public String getSymbol() {
        return symbol;
    }

    /** The Java keyword; empty for package visibility. */
    public String getKeyword() {
        return keyword;
    }

    /** Whether a member with this visibility may override one with the other visibility. */
    public boolean isAtLeast(Visibility other) {
        return ordinal() <= other.ordinal();
    }

    @Override
    public String toString() {
        return keyword.isEmpty() ? "package" : keyword;
    }
}
