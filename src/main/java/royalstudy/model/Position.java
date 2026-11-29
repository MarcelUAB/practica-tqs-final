package royalstudy.model;

import java.util.Optional;

// Casilla del tablero 3x3. Columnas de a-c, filas 1-3
public record Position(int row, int col) {
    public static final int SIZE = 3;

    public boolean isInside(){
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public Position offset(int dRow, int dCol){
        return new Position(row + dRow, col + dCol);
    }

    public int index() {
        return row * SIZE + col;
    }

    public static Position fromIndex(int index) {
        // Precondición: el índice está dentro del tablero (0..SIZE*SIZE-1)
        assert index >= 0 && index < SIZE * SIZE : "indice fuera de rango: " + index;
        Position result = new Position(index / SIZE, index % SIZE);
        // Postcondición: la casilla está dentro del tablero y su índice coincide
        assert result.isInside() && result.index() == index;
        return result;
    }

    public static Optional<Position> parse(String text) {
        if (text == null || text.length() != 2) {
            return Optional.empty();
        }
        Position p = new Position(
                text.charAt(1) - '1',
                Character.toLowerCase(text.charAt(0)) - 'a');
        return p.isInside() ? Optional.of(p) : Optional.empty();
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + col) + (row + 1);
    }
}
