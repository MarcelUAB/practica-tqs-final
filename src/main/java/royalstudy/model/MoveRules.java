package royalstudy.model;

import java.util.ArrayList;
import java.util.List;

/** Reglas de movimiento: en este solitario cualquier pieza puede capturar a otra. */
public final class MoveRules {

    private static final int[][] KING_STEPS = {
        {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };

    private MoveRules() {
    }

    /** Movimientos posibles de la pieza situada en una casilla. */
    public static List<Move> legalMovesFrom(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        if (board.pieceAt(from) == PieceType.KING) {
            addSteps(from, KING_STEPS, moves);
        }
        return moves;
    }

    /** Rey y caballo: saltos fijos; no les afectan las piezas intermedias. */
    private static void addSteps(Position from, int[][] deltas, List<Move> out) {
        for (int[] d : deltas) {
            Position to = from.offset(d[0], d[1]);
            if (to.isInside()) {
                out.add(new Move(from, to));
            }
        }
    }
}
