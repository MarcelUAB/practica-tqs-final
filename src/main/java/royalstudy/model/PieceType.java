package royalstudy.model;

/** Tipos de pieza del juego. Cada tipo aparece como máximo una vez en el tablero. */
public enum PieceType {
    KING('K', "Rey"),
    QUEEN('Q', "Dama"),
    ROOK('R', "Torre"),
    BISHOP('B', "Alfil"),
    KNIGHT('N', "Caballo");

    private final char symbol;
    private final String displayName;

    PieceType(char symbol, String displayName) {
        this.symbol = symbol;
        this.displayName = displayName;
    }

    /** Letra con la que se dibuja la pieza. */
    public char symbol() {
        return symbol;
    }

    /** Nombre que se muestra al jugador. */
    public String displayName() {
        return displayName;
    }
}
