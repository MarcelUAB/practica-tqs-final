package royalstudy.model;
import java.util.Map;
import java.util.Optional;

/** Estado inmutable del tablero 3x3: cada cambio devuelve un tablero nuevo. */
public final class Board {
    private Board() {
    }

    /** Tablero sin piezas. */
    public static Board empty() {
        return null; // esqueleto
    }

    /** Pieza de la casilla, o null si está vacía. */
    public PieceType pieceAt(Position p) {
        return null; // esqueleto
    }

    /** Indica si la casilla está vacía. */
    public boolean isEmpty(Position p) {
        return false; // esqueleto
    }

    /** Tablero nuevo con la pieza colocada en la casilla. */
    public Board withPiece(Position p, PieceType type) {
        return null; // esqueleto
    }

    /** Tablero nuevo tras aplicar el movimiento (sin validarlo; captura si hay pieza). */
    public Board apply(Move move) {
        return null; // esqueleto
    }

    /** Número de piezas en el tablero. */
    public int pieceCount() {
        return -1; // esqueleto
    }

    /** Casilla de la pieza dada, si está en el tablero. */
    public Optional<Position> find(PieceType type) {
        return Optional.empty(); // esqueleto
    }

    /** Piezas presentes, en orden de casilla. */
    public Map<Position, PieceType> pieces() {
        return Map.of(); // esqueleto
    }
}
