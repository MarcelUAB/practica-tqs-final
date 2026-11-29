package royalstudy.model;

/** Objetivo: que una pieza concreta termine en una casilla concreta. */
public record PieceOnSquareGoal(PieceType type, Position target) implements Goal {

    @Override
    public boolean isSatisfied(Board board) {
        return board.pieceAt(target) == type;
    }

    @Override
    public String describe() {
        return "Coloca la pieza " + type.displayName() + " (" + type.symbol()
                + ") en la casilla " + target;    }
}
