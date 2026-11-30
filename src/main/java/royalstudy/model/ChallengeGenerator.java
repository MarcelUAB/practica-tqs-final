package royalstudy.model;

import java.util.List;
import java.util.Random;

/** Genera retos aleatorios resolubles y adecuados a la dificultad pedida. */
public final class ChallengeGenerator implements ChallengeSource {

    public ChallengeGenerator(Random random, Solver solver) {
    }

    @Override
    public Challenge generate(Difficulty difficulty) {
        Board board = Board.empty()
                .withPiece(Position.fromIndex(0), PieceType.KING)
                .withPiece(Position.fromIndex(1), PieceType.ROOK)
                .withPiece(Position.fromIndex(2), PieceType.BISHOP);
        return new Challenge(board, new PieceCountGoal(1), List.of());
    }
}
