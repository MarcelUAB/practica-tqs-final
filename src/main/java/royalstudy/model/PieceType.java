package royalstudy.model;

public enum PieceType {
    KING('K'),
    QUEEN('Q');

    private final char symbol;

    PieceType(char symbol) {
        this.symbol = symbol;
    }

    /** Letra con la que se dibuja la pieza. */
    public char symbol() {
        return symbol;
    }
}
