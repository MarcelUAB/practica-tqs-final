package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests de PieceCountGoal. */
class PieceCountGoalTest {
    // Tablero con n piezas distintas en las primeras casillas.
    private static Board boardWith(int n) {
        Board board = Board.empty();
        for (int i = 0; i < n; i++) {
            board = board.withPiece(Position.fromIndex(i), PieceType.values()[i]);
        }
        return board;
    }

    // isSatisfied: objetivo 1; caso que cumple y caso con una pieza de más.
    @Test
    void goalOfOnePiece() {
        assertTrue(new PieceCountGoal(1).isSatisfied(boardWith(1)));
        assertFalse(new PieceCountGoal(1).isSatisfied(boardWith(2)));
    }

    // isSatisfied: valores límite alrededor de N=2 (N-1, N, N+1).
    @Test
    void boundariesAroundTarget() {
        PieceCountGoal goal = new PieceCountGoal(2);
        assertFalse(goal.isSatisfied(boardWith(1)));
        assertTrue(goal.isSatisfied(boardWith(2)));
        assertFalse(goal.isSatisfied(boardWith(3)));
    }

    // describe: partición singular (N = 1).
    @Test
    void describeSingular() {
        assertEquals("Deja exactamente 1 pieza en el tablero (captura las demás)",
                new PieceCountGoal(1).describe());
    }

    // describe: partición plural (N > 1), límite en 2.
    @Test
    void describePlural() {
        assertEquals("Deja exactamente 2 piezas en el tablero (captura las demás)",
                new PieceCountGoal(2).describe());
    }
}
