package royalstudy.model;

import java.util.List;
import java.util.Optional;

/** Estado y reglas de una partida en solitario. */
public final class Game {

    private final ChallengeSource source;
    private final Solver solver;
    private Challenge challenge;
    private Phase phase = Phase.FINISHED;

    public enum Phase { AWAITING_ESTIMATE, PLAYING, FINISHED }

    public enum MoveResult { ILLEGAL, OK, GOAL_REACHED, OUT_OF_MOVES }

    public enum Outcome { PERFECT, SOLVED_NOT_OPTIMAL, FAILED }

    public Game(ChallengeSource source, Solver solver) {
        this.source = source;
        this.solver = solver;
    }

    public void startNewChallenge(Difficulty difficulty) {
        challenge = source.generate(difficulty);
        phase = Phase.AWAITING_ESTIMATE;
    }

    public void declareEstimate(int movesEstimate) {
    }

    public MoveResult playMove(Move move) {
        return null; // esqueleto
    }

    public boolean undo() {
        return false; // esqueleto
    }

    public boolean resetAttempt() {
        return false; // esqueleto
    }

    public boolean giveUp() {
        return false; // esqueleto
    }

    public Optional<Move> hint() {
        return Optional.empty(); // esqueleto
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public Board getCurrentBoard() {
        return null; // esqueleto
    }

    public List<Move> getMovesPlayed() {
        return List.of(); // esqueleto
    }

    public int getEstimate() {
        return 0; // esqueleto
    }

    public int getMovesLeft() {
        return 0; // esqueleto
    }

    public Phase getPhase() {
        return phase;
    }

    public int getScore() {
        return 0; // esqueleto
    }

    public int getRounds() {
        return 0; // esqueleto
    }

    public Outcome getLastOutcome() {
        return null; // esqueleto
    }
}