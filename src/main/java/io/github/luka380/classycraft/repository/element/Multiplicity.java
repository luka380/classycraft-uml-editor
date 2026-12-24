package io.github.luka380.classycraft.repository.element;

/** How many objects an association leads to. */
public enum Multiplicity {
    ONE("1", "One"),
    MANY("0..*", "Many (a list)");

    private final String symbol;
    private final String label;

    Multiplicity(String symbol, String label) {
        this.symbol = symbol;
        this.label = label;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return label;
    }
}
