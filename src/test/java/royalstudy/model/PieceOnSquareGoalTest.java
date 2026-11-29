package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests de PieceOnSquareGoal. */
class PieceOnSquareGoalTest {
    private final Position target = new Position(2, 2); // c3
    private final PieceOnSquareGoal goal = new PieceOnSquareGoal(PieceType.KNIGHT, target);

    // isSatisfied: pieza pedida en el destino, y destino vacío.
    @Test
    void expectedPieceOrEmptyTarget() {
        assertTrue(goal.isSatisfied(Board.empty().withPiece(target, PieceType.KNIGHT)));
        assertFalse(goal.isSatisfied(Board.empty()));
    }

    // isSatisfied: partición "otra pieza en el destino".
    @Test
    void otherPieceOnTarget() {
        assertFalse(goal.isSatisfied(Board.empty().withPiece(target, PieceType.ROOK)));
    }

    // isSatisfied: partición "pieza correcta en otra casilla" (la contigua).
    @Test
    void expectedPieceOnAnotherSquare() {
        Board board = Board.empty().withPiece(new Position(2, 1), PieceType.KNIGHT);
        assertFalse(goal.isSatisfied(board));
    }

    // describe: caballo a c3.
    @Test
    void describeKnight() {
        assertEquals("Coloca la pieza Caballo (N) en la casilla c3", goal.describe());
    }

    // describe: otra pieza y otra casilla (esquina a1).
    @Test
    void describeRook() {
        assertEquals("Coloca la pieza Torre (R) en la casilla a1",
                new PieceOnSquareGoal(PieceType.ROOK, new Position(0, 0)).describe());
    }
}
