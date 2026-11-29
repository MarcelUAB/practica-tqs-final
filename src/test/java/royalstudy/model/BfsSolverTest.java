package royalstudy.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests del solver por búsqueda en anchura. */
class BfsSolverTest {

    private static final Position A1 = new Position(0, 0);
    private static final Position A3 = new Position(2, 0);
    private static final Position C3 = new Position(2, 2);

    private final BfsSolver solver = new BfsSolver();

    /** Tablero con una torre en A1 y un rey en C3. */
    private static Board rookAndKing() {
        return Board.empty()
                .withPiece(A1, PieceType.ROOK)
                .withPiece(C3, PieceType.KING);
    }

    /** Aplica los movimientos en orden, comprobando que cada uno es legal. */
    private static Board play(Board board, List<Move> moves) {
        Board current = board;
        for (Move move : moves) {
            assertTrue(MoveRules.isLegal(current, move));
            current = current.apply(move);
        }
        return current;
    }

    // ---------- solve (versión 1: objetivo ya cumplido) ----------

    /** Caja negra, valor límite: si el objetivo ya se cumple, la solución tiene 0 movimientos. */
    @Test
    void solveAlreadySatisfiedReturnsEmptyPath() {
        Goal goal = new PieceOnSquareGoal(PieceType.ROOK, A1);
        assertEquals(Optional.of(List.of()), solver.solve(rookAndKing(), goal));
    }

    // ---------- solve (versión 2: objetivo inalcanzable) ----------

    /** Caja negra, partición equivalente: no se puede quedar sin piezas (0 es inalcanzable). */
    @Test
    void solveUnreachableGoalReturnsEmpty() {
        assertTrue(solver.solve(rookAndKing(), new PieceCountGoal(0)).isEmpty());
    }

    /** Caja negra, partición equivalente: una pieza que no está en el tablero no puede aparecer. */
    @Test
    void solveMissingPieceGoalReturnsEmpty() {
        Goal goal = new PieceOnSquareGoal(PieceType.QUEEN, A1);
        assertTrue(solver.solve(rookAndKing(), goal).isEmpty());
    }

    // ---------- solve (versión 3: objetivo a un movimiento) ----------

    /** Caja negra, partición equivalente: objetivo a 1 movimiento (la torre sube a A3). */
    @Test
    void solveOneMoveGoalReturnsThatMove() {
        Goal goal = new PieceOnSquareGoal(PieceType.ROOK, A3);
        assertEquals(Optional.of(List.of(new Move(A1, A3))), solver.solve(rookAndKing(), goal));
    }
}