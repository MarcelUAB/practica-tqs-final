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
    private static final int[][] ROOK_DIRS = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final int[][] BISHOP_DIRS = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

    private MoveRules() {
    }

    /** Todos los movimientos posibles del tablero. */
    public static List<Move> legalMoves(Board board) {
        assert board != null : "tablero nulo";
        List<Move> moves = new ArrayList<>();
        for (Position from : board.pieces().keySet()) {
            moves.addAll(legalMovesFrom(board, from));
        }
        return moves;
    }

    /** Movimientos posibles de la pieza situada en una casilla. */
    public static List<Move> legalMovesFrom(Board board, Position from) {
        // Precondiciones
        assert board != null : "tablero nulo";
        assert from != null && from.isInside() : "casilla no valida";
        PieceType type = board.pieceAt(from);
        if (type == null) {
            return List.of();
        }
        List<Move> moves = new ArrayList<>();
        switch (type) {
            case KING -> addSteps(from, KING_STEPS, moves);
            case KNIGHT -> addSteps(from, KNIGHT_JUMPS, moves);
            case ROOK -> addSlides(board, from, ROOK_DIRS, moves);
            case BISHOP -> addSlides(board, from, BISHOP_DIRS, moves);
            case QUEEN -> {
                addSlides(board, from, ROOK_DIRS, moves);
                addSlides(board, from, BISHOP_DIRS, moves);
            }
        }
        return moves;
    }

    /** Indica si el movimiento está permitido. */
    public static boolean isLegal(Board board, Move move) {
        assert move != null : "movimiento nulo";
        return legalMovesFrom(board, move.from()).contains(move);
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

    /** Piezas deslizantes: avanzan hasta el borde o hasta capturar. */
    private static void addSlides(Board board, Position from, int[][] dirs, List<Move> out) {
        for (int[] d : dirs) {
            Position to = from.offset(d[0], d[1]);
            while (to.isInside()) {
                out.add(new Move(from, to));
                if (!board.isEmpty(to)) {
                    break;
                }
                to = to.offset(d[0], d[1]);
            }
        }
    }
}
