package royalstudy.model;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** Estado inmutable del tablero 3x3: cada cambio devuelve un tablero nuevo. */
public final class Board {
    private final PieceType[] cells;

    private Board(PieceType[] cells) {
        this.cells = cells;
    }

    /** Tablero sin piezas. */
    public static Board empty() {
        return new Board(new PieceType[Position.SIZE * Position.SIZE]);
    }

    /** Pieza de la casilla, o null si está vacía. */
    public PieceType pieceAt(Position p) {
        // Precondición: la casilla está dentro del tablero
        assert p.isInside() : "casilla fuera del tablero: " + p;
        return cells[p.index()];
    }

    /** Indica si la casilla está vacía. */
    public boolean isEmpty(Position p) {
        return pieceAt(p) == null;
    }

    /** Tablero nuevo con la pieza colocada en la casilla. */
    public Board withPiece(Position p, PieceType type) {
        // Precondiciones
        assert p.isInside() : "casilla fuera del tablero: " + p;
        assert type != null : "tipo de pieza nulo";
        PieceType[] copy = cells.clone();
        copy[p.index()] = type;
        Board result = new Board(copy);
        // Postcondición: la pieza queda en la casilla
        assert result.pieceAt(p) == type;
        return result;
    }

    /** Tablero nuevo tras aplicar el movimiento (sin validarlo; captura si hay pieza). */
    public Board apply(Move move) {
        //Precondiciones
        assert move.from().isInside() && move.to().isInside() : "movimiento fuera del tablero";
        assert !move.from().equals(move.to()) : "origen y destino iguales";
        assert !isEmpty(move.from()) : "no hay pieza en el origen";

        PieceType[] copy = cells.clone();
        copy[move.to().index()] = copy[move.from().index()];
        copy[move.from().index()] = null;
        Board result = new Board(copy);

        assert result.isEmpty(move.from()) : "el origen debe quedar vacio";
        assert result.pieceAt(move.to()) == pieceAt(move.from()) : "pieza no movida";
        return result;
    }

    /** Número de piezas en el tablero. */
    public int pieceCount() {
        int count = 0;
        for (PieceType type : cells) {
            if (type != null) {
                count++;
            }
        }
        return count;
    }

    /** Casilla de la pieza dada, si está en el tablero. */
    public Optional<Position> find(PieceType type) {
        assert type != null : "tipo de pieza null";
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] == type) {
                return Optional.of(Position.fromIndex(i));
            }
        }
        return Optional.empty();
    }

    /** Piezas presentes, en orden de casilla. */
    public Map<Position, PieceType> pieces() {
        Map<Position, PieceType> map = new LinkedHashMap<>();
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] != null) {
                map.put(Position.fromIndex(i), cells[i]);
            }
        }
        return map;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Board other && Arrays.equals(cells, other.cells);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(cells);
    }
}
