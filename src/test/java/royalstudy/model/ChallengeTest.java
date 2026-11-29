package royalstudy.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests del reto. */
class ChallengeTest {

    /** Caja negra, partición equivalente: el óptimo es el tamaño de la solución. */
    @Test
    void optimalMovesIsSolutionSize() {
        List<Move> solution = List.of(
                new Move(new Position(0, 0), new Position(0, 1)),
                new Move(new Position(0, 1), new Position(0, 2)));
        Challenge challenge = new Challenge(Board.empty(), new PieceCountGoal(1), solution);
        assertEquals(2, challenge.optimalMoves());
    }
}