package royalstudy.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/** Genera retos aleatorios resolubles y adecuados a la dificultad pedida. */
public final class ChallengeGenerator implements ChallengeSource {

    private static final int MAX_ATTEMPTS = 5000;
    private static final int MIN_PIECES = 3;

    private final Random random;
    private final Solver solver;

    public ChallengeGenerator(Random random, Solver solver) {
        assert random != null : "random nulo";
        assert solver != null : "solver nulo";
        this.random = random;
        this.solver = solver;
    }

    public ChallengeGenerator() {
        this(new Random(), new BfsSolver());
    }

    @Override
    public Challenge generate(Difficulty difficulty) {
        assert difficulty != null : "dificultad nula";
        Challenge closest = null;
        for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
            Board board = randomBoard();
            Goal goal = randomGoal(board);
            if (goal.isSatisfied(board)) {
                continue;
            }
            Optional<List<Move>> solution = solver.solve(board, goal);
            if (solution.isEmpty()) {
                continue;
            }
            Challenge candidate = new Challenge(board, goal, solution.get());
            if (difficulty.accepts(candidate.optimalMoves())) {
                return candidate;
            }
            if (closest == null || isCloser(difficulty, candidate, closest)) {
                closest = candidate;
            }
        }
        if (closest == null) {
            throw new IllegalStateException("No se pudo generar ningún reto resoluble");
        }
        return closest;
    }

    private static boolean isCloser(Difficulty difficulty, Challenge a, Challenge b) {
        return difficulty.distance(a.optimalMoves()) < difficulty.distance(b.optimalMoves());
    }

    private Board randomBoard() {
        List<PieceType> types = new ArrayList<>(List.of(PieceType.values()));
        Collections.shuffle(types, random);
        int count = MIN_PIECES + random.nextInt(types.size() - MIN_PIECES + 1);
        List<Integer> squares = new ArrayList<>();
        for (int i = 0; i < Position.SIZE * Position.SIZE; i++) {
            squares.add(i);
        }
        Collections.shuffle(squares, random);
        Board board = Board.empty();
        for (int i = 0; i < count; i++) {
            board = board.withPiece(Position.fromIndex(squares.get(i)), types.get(i));
        }
        return board;
    }

    private Goal randomGoal(Board board) {
        if (random.nextBoolean()) {
            List<PieceType> present = new ArrayList<>(board.pieces().values());
            PieceType type = present.get(random.nextInt(present.size()));
            Position target = Position.fromIndex(random.nextInt(Position.SIZE * Position.SIZE));
            return new PieceOnSquareGoal(type, target);
        }
        return new PieceCountGoal(1 + random.nextInt(board.pieceCount() - 1));
    }
}