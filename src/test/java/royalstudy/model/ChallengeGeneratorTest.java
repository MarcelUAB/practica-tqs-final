package royalstudy.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.Test;

/** Tests del generador de retos. */
class ChallengeGeneratorTest {

    private static List<Move> moves(int count) {
        List<Move> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(new Move(Position.fromIndex(0), Position.fromIndex(1)));
        }
        return list;
    }

    private static ChallengeGenerator generatorWith(int moveCount) {
        StubSolver solver = new StubSolver(Optional.of(moves(moveCount)));
        return new ChallengeGenerator(new Random(42), solver);
    }

    @Test
    void generateBoardHasThreeToFivePiecesAndGoalNotSatisfied() {
        Challenge challenge = generatorWith(1).generate(Difficulty.EASY);

        assertTrue(challenge.board().pieceCount() >= 3);
        assertTrue(challenge.board().pieceCount() <= 5);
        assertFalse(challenge.goal().isSatisfied(challenge.board()));
    }
}