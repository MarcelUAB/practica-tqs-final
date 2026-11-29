package royalstudy.model;

/** Objetivo: dejar exactamente N piezas en el tablero (capturando las demás). */
public record PieceCountGoal(int remaining) implements Goal {

    @Override
    public boolean isSatisfied(Board board) {
        return board.pieceCount() == remaining;
    }

    @Override
    public String describe() {
        return "Deja exactamente " + remaining + " pieza en el tablero (captura las demás)";
    }
}
