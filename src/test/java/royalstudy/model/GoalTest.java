package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests de Goal. */
class GoalTest {
    // Contrato (caja negra): las dos implementaciones se usan a través de Goal.
    @Test
    void implementationsWorkThroughTheInterface() {
        Position a1 = new Position(0, 0);
        Board board = Board.empty().withPiece(a1, PieceType.KING);
        Goal[] goals = {new PieceCountGoal(1), new PieceOnSquareGoal(PieceType.KING, a1)};
        for (Goal goal : goals) {
            assertTrue(goal.isSatisfied(board));
            assertFalse(goal.describe().isBlank());
        }
    }
}
