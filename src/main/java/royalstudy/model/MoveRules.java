package royalstudy.model;

import java.util.ArrayList;
import java.util.List;

/** Reglas de movimiento: en este solitario cualquier pieza puede capturar a otra. */
public final class MoveRules {

    private static final int[][] KING_STEPS = {
        {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };
    private static final int[][] KNIGHT_JUMPS = {
        {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    private MoveRules() {
    }

    /** Movimientos posibles de la pieza situada en una casilla. */
    public static List<Move> legalMovesFrom(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        PieceType type = board.pieceAt(from);
        if (type == PieceType.KING) {
            addSteps(from, KING_STEPS, moves);
        } else if (type == PieceType.KNIGHT) {
            addSteps(from, KNIGHT_JUMPS, moves);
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
