package db.util;

public enum ComparisonOperators {
    LESS("<"),
    LEQ("<="),
    EQUAL("="),
    GEQ(">="),
    GTR(">");

    private final String symbol;

    ComparisonOperators(final String symbol) {
        this.symbol = symbol;
    }

    public String symbol() {
        return symbol;
    }

    public static ComparisonOperators fromSymbol(String symbol) {
        for (ComparisonOperators p : values()) {
            if (p.symbol() == symbol) return p;
        }
        throw new IllegalArgumentException("Wrong Symbol of: " + symbol);
    }
}
