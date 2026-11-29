package royalstudy.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Estado y reglas de una partida en solitario. */
public final class Game {

    private final ChallengeSource source;
    private final Solver solver;
    private Challenge challenge;
    private Phase phase = Phase.FINISHED;
    private final List<Move> moves = new ArrayList<>();
    private Board current;
    private int estimate;
    private Outcome lastOutcome;
    private int score;
    private int rounds;
    public enum Phase { AWAITING_ESTIMATE, PLAYING, FINISHED }

    public enum MoveResult { ILLEGAL, OK, GOAL_REACHED, OUT_OF_MOVES }

    public enum Outcome { PERFECT, SOLVED_NOT_OPTIMAL, FAILED }

    public Game(ChallengeSource source, Solver solver) {
        assert source != null && solver != null : "dependencias nulas";
        this.source = source;
        this.solver = solver;
    }

    public void startNewChallenge(Difficulty difficulty) {
        assert difficulty != null : "dificultad nula";
        challenge = source.generate(difficulty);
        current = challenge.board();
        moves.clear();
        estimate = 0;
        lastOutcome = null;
        phase = Phase.AWAITING_ESTIMATE;
    }

    public void declareEstimate(int movesEstimate) {
        if (phase != Phase.AWAITING_ESTIMATE) {
            throw new IllegalStateException("Ya has hecho la estimación de este reto");
        }
        if (movesEstimate < 1) {
            throw new IllegalArgumentException("La estimación debe ser al menos 1");
        }
        estimate = movesEstimate;
        phase = Phase.PLAYING;
    }

    public MoveResult playMove(Move move) {
        assert move != null : "movimiento nulo";
        requirePhase(Phase.PLAYING);
        if (!MoveRules.isLegal(current, move)) {
            return MoveResult.ILLEGAL;
        }
        current = current.apply(move);
        moves.add(move);

        if (challenge.goal().isSatisfied(current)) {
            finish(true);
            return MoveResult.GOAL_REACHED;
        }
        if (moves.size() >= estimate) {
            finish(false);
            return MoveResult.OUT_OF_MOVES;
        }
        return MoveResult.OK;
    }
    private void requirePhase(Phase expected) {
        if (phase != expected) {
            throw new IllegalStateException("Acción no válida en la fase " + phase);
        }
    }
    public boolean undo() {
        if(phase != Phase.PLAYING || moves.isEmpty()) {
            return false;
        }
        moves.remove(moves.size() - 1);
        current = challenge.board();
        for (Move m : moves) {
            current = current.apply(m);
        }
        return true;
    }

    public boolean resetAttempt() {
        if(phase != Phase.PLAYING) {
            return false;
        }
        moves.clear();
        current = challenge.board();
        return true;
    }

    public boolean giveUp() {
        if(phase == Phase.FINISHED) {
            return false;
        }
        finish(false);
        return true;
    }

    public Optional<Move> hint() {
        requirePhase(Phase.PLAYING);
        return solver.solve(current, challenge.goal())
                .flatMap(path -> path.stream().findFirst());
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public Board getCurrentBoard() {
        return current;
    }

    public List<Move> getMovesPlayed() {
        return Collections.unmodifiableList(moves);
    }

    public int getEstimate() {
        return estimate;
    }

    public int getMovesLeft() {
        return estimate - moves.size();
    }

    public Phase getPhase() {
        return phase;
    }

    public int getScore() {
        return score;
    }

    public int getRounds() {
        return rounds;
    }

    private void finish(boolean solved) {
        phase = Phase.FINISHED;
        rounds++;
        if(solved && estimate == challenge.optimalMoves()){
            lastOutcome = Outcome.PERFECT;
            score++;
        } else if(solved) {
            lastOutcome = Outcome.SOLVED_NOT_OPTIMAL;
        } else {
            lastOutcome = Outcome.FAILED;
        }
        // Postcondición: la ronda ha terminado y nunca hay más puntos que rondas
        assert phase == Phase.FINISHED && score <= rounds;
    }

    public Outcome getLastOutcome() {
        return lastOutcome;
    }
}