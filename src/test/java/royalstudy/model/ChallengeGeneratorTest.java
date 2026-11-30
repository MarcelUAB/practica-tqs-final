package royalstudy.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void generateReturnsSolverSolutionWhenDifficultyAccepts() {
        StubSolver solver = new StubSolver(Optional.of(moves(1)));
        ChallengeGenerator generator = new ChallengeGenerator(new Random(42), solver);

        Challenge challenge = generator.generate(Difficulty.EASY);

        assertEquals(1, challenge.optimalMoves());
        assertEquals(challenge.board(), solver.lastBoard());
        assertEquals(challenge.goal(), solver.lastGoal());
    }

    @Test
    void generateAcceptsMoveCountsOnDifficultyLimits() {
        assertEquals(2, generatorWith(2).generate(Difficulty.EASY).optimalMoves());
        assertEquals(3, generatorWith(3).generate(Difficulty.MEDIUM).optimalMoves());
        assertEquals(4, generatorWith(4).generate(Difficulty.HARD).optimalMoves());
    }

    @Test
    void generateThrowsWhenNoChallengeIsSolvable() {
        StubSolver solver = new StubSolver(Optional.empty());
        ChallengeGenerator generator = new ChallengeGenerator(new Random(42), solver);

        assertThrows(IllegalStateException.class, () -> generator.generate(Difficulty.EASY));
    }

    @Test
    void generateReturnsClosestChallengeWhenNoneMatchesDifficulty() {
        assertEquals(1, generatorWith(1).generate(Difficulty.HARD).optimalMoves());
        assertEquals(3, generatorWith(3).generate(Difficulty.EASY).optimalMoves());
    }

    @Test
    void generateRejectsNullDifficulty() {
        assertThrows(AssertionError.class, () -> generatorWith(1).generate(null));
    }

    @Test
    void constructorRejectsNullCollaborators() {
        StubSolver solver = new StubSolver(Optional.empty());

        assertThrows(AssertionError.class, () -> new ChallengeGenerator(null, solver));
        assertThrows(AssertionError.class, () -> new ChallengeGenerator(new Random(), null));
    }

    @Test
    void defaultGeneratorProducesSolvableChallengeOfRequestedDifficulty() {
        Challenge challenge = new ChallengeGenerator().generate(Difficulty.EASY);

        assertTrue(Difficulty.EASY.accepts(challenge.optimalMoves()));
        assertFalse(challenge.goal().isSatisfied(challenge.board()));
    }
}