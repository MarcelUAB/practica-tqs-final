package royalstudy.model;

import java.util.Optional;

// Casilla del tablero 3x3. Columnas de a-c, filas 1-3
public record Position(int row, int col) {
    public static final int SIZE = 3;

    public boolean isInside(){
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    public Position offset(int dRow, int dCol){
        return new Position(row + dRow, col); //v1: solo mueve la fila
    }

    public int index() {
        return -1;
    }

    public static Position fromIndex(int index) {
        return null;
    }

    public static Optional<Position> parse(String text) {
        return Optional.empty();
    }

    @Override
    public String toString() {
        return "";
    }
}
