package royalstudy.model;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de la partida. Se usan dobles de prueba escritos a mano. */
class GameTest {

    private static final Position A1 = new Position(0, 0);
    private static final Position A2 = new Position(1, 0);
    private static final Position A3 = new Position(2, 0);
    private static final Position C1 = new Position(0, 2);
    private static final Position C3 = new Position(2, 2);

    /** Reto de 1 movimiento óptimo: la torre va de A1 a A3. */
    private static Challenge oneMoveChallenge() {
        Board board = Board.empty()
                .withPiece(A1, PieceType.ROOK)
                .withPiece(C3, PieceType.KING);
        return new Challenge(board, new PieceOnSquareGoal(PieceType.ROOK, A3),
                List.of(new Move(A1, A3)));
    }

    /** Reto de 2 movimientos óptimos: la torre captura al rey en C3. */
    private static Challenge twoMovesChallenge() {
        Board board = Board.empty()
                .withPiece(A1, PieceType.ROOK)
                .withPiece(C3, PieceType.KING);
        return new Challenge(board, new PieceOnSquareGoal(PieceType.ROOK, C3),
                List.of(new Move(A1, C1), new Move(C1, C3)));
    }

    /** Partida con el reto dado y un solver que nunca encuentra solución. */
    private static Game gameWith(Challenge challenge) {
        return new Game(new StubChallengeSource(challenge), new StubSolver(Optional.empty()));
    }

    /** Partida con el reto iniciado y la estimación ya declarada (fase PLAYING). */
    private static Game playingGame(Challenge challenge, int estimate) {
        Game game = gameWith(challenge);
        game.startNewChallenge(Difficulty.EASY);
        game.declareEstimate(estimate);
        return game;
    }

    /** Juega la torre A1-A2, A2-A1... (nunca cumple el objetivo C3). */
    private static void shuttle(Game game, int count) {
        for (int i = 0; i < count; i++) {
            game.playMove(i % 2 == 0 ? new Move(A1, A2) : new Move(A2, A1));
        }
    }

    // ---------- startNewChallenge (versión 1) ----------

    /** Caja negra, partición equivalente: una partida nueva está en fase FINISHED. */
    @Test
    void newGameStartsFinished() {
        assertEquals(Game.Phase.FINISHED, gameWith(oneMoveChallenge()).getPhase());
    }

    /** Caja negra, partición equivalente: tras iniciar un reto se espera la estimación. */
    @Test
    void startNewChallengeWaitsForEstimate() {
        Game game = gameWith(oneMoveChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertEquals(Game.Phase.AWAITING_ESTIMATE, game.getPhase());
    }

    /** Caja negra, partición equivalente: el reto de la partida es el de la fuente. */
    @Test
    void startNewChallengeUsesChallengeFromSource() {
        Challenge challenge = oneMoveChallenge();
        Game game = gameWith(challenge);
        game.startNewChallenge(Difficulty.EASY);
        assertSame(challenge, game.getChallenge());
    }

    // ---------- startNewChallenge (versión 2: estado inicial y contrato) ----------

    /** Caja negra: se pide a la fuente (doble a mano) la dificultad indicada. */
    @Test
    void startNewChallengeRequestsGivenDifficulty() {
        StubChallengeSource source = new StubChallengeSource(oneMoveChallenge());
        Game game = new Game(source, new StubSolver(Optional.empty()));
        game.startNewChallenge(Difficulty.HARD);
        assertEquals(1, source.calls());
        assertEquals(Difficulty.HARD, source.lastDifficulty());
    }

    /** Caja negra: el tablero actual es el inicial del reto, sin jugadas ni estimación. */
    @Test
    void startNewChallengeSetsInitialStateOfRound() {
        Challenge challenge = oneMoveChallenge();
        Game game = gameWith(challenge);
        game.startNewChallenge(Difficulty.EASY);
        assertEquals(challenge.board(), game.getCurrentBoard());
        assertTrue(game.getMovesPlayed().isEmpty());
        assertEquals(0, game.getEstimate());
        assertNull(game.getLastOutcome());
    }

    /** Contrato, precondición: la dificultad no puede ser nula. */
    @Test
    void startNewChallengeNullDifficultyViolatesPrecondition() {
        Game game = gameWith(oneMoveChallenge());
        assertThrows(AssertionError.class, () -> game.startNewChallenge(null));
    }

    /** Contrato, precondición: el constructor exige fuente de retos y solver. */
    @Test
    void constructorNullDependenciesViolatePrecondition() {
        StubSolver solver = new StubSolver(Optional.empty());
        StubChallengeSource source = new StubChallengeSource(oneMoveChallenge());
        assertThrows(AssertionError.class, () -> new Game(null, solver));
        assertThrows(AssertionError.class, () -> new Game(source, null));
    }

    // ---------- declareEstimate (versión 1) ----------

    /** Caja negra, partición equivalente: una estimación válida pasa a la fase PLAYING. */
    @Test
    void declareEstimateValidMovesToPlaying() {
        Game game = gameWith(oneMoveChallenge());
        game.startNewChallenge(Difficulty.EASY);
        game.declareEstimate(3);
        assertEquals(Game.Phase.PLAYING, game.getPhase());
        assertEquals(3, game.getEstimate());
    }

    /** Caja negra, partición equivalente: sin jugadas, quedan tantas como la estimación. */
    @Test
    void declareEstimateSetsMovesLeft() {
        assertEquals(4, playingGame(oneMoveChallenge(), 4).getMovesLeft());
    }

    // ---------- declareEstimate (versión 2: límites y estados inválidos) ----------

    /** Caja negra, valor límite: la estimación mínima válida es 1. */
    @Test
    void declareEstimateOneIsValid() {
        assertEquals(1, playingGame(oneMoveChallenge(), 1).getEstimate());
    }

    /** Caja negra, valor frontera: 0 se rechaza y la fase no cambia. */
    @Test
    void declareEstimateZeroIsRejected() {
        Game game = gameWith(oneMoveChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertThrows(IllegalArgumentException.class, () -> game.declareEstimate(0));
        assertEquals(Game.Phase.AWAITING_ESTIMATE, game.getPhase());
    }

    /** Caja negra, partición equivalente: una estimación negativa se rechaza. */
    @Test
    void declareEstimateNegativeIsRejected() {
        Game game = gameWith(oneMoveChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertThrows(IllegalArgumentException.class, () -> game.declareEstimate(-5));
    }

    /** Caja negra, partición equivalente: no se puede estimar dos veces el mismo reto. */
    @Test
    void declareEstimateTwiceIsRejected() {
        Game game = playingGame(oneMoveChallenge(), 2);
        assertThrows(IllegalStateException.class, () -> game.declareEstimate(3));
    }

    /** Caja negra, partición equivalente: no se puede estimar sin un reto iniciado. */
    @Test
    void declareEstimateBeforeStartIsRejected() {
        Game game = gameWith(oneMoveChallenge());
        assertThrows(IllegalStateException.class, () -> game.declareEstimate(2));
    }

    // ---------- playMove (versión 1: jugada normal) ----------

    /** Path coverage, camino 4: jugada legal que no termina la ronda devuelve OK. */
    @Test
    void playMoveLegalNotFinishingReturnsOk() {
        Game game = playingGame(twoMovesChallenge(), 3);
        assertEquals(Game.MoveResult.OK, game.playMove(new Move(A1, C1)));
    }

    /** Caja negra: la jugada se aplica al tablero y queda registrada. */
    @Test
    void playMoveAppliesMoveAndRecordsIt() {
        Game game = playingGame(twoMovesChallenge(), 3);
        Move move = new Move(A1, C1);
        game.playMove(move);
        assertEquals(PieceType.ROOK, game.getCurrentBoard().pieceAt(C1));
        assertTrue(game.getCurrentBoard().isEmpty(A1));
        assertEquals(List.of(move), game.getMovesPlayed());
        assertEquals(2, game.getMovesLeft());
    }

    /** Caja negra: un reto nuevo descarta las jugadas de la partida anterior. */
    @Test
    void startNewChallengeDiscardsMovesOfPreviousRound() {
        Game game = playingGame(twoMovesChallenge(), 3);
        game.playMove(new Move(A1, C1));
        game.startNewChallenge(Difficulty.EASY);
        assertTrue(game.getMovesPlayed().isEmpty());
        assertEquals(0, game.getEstimate());
    }

    // ---------- playMove (versión 2: jugada ilegal y objetivo alcanzado) ----------

    /** Path coverage, camino 1: jugada ilegal devuelve ILLEGAL y no cambia el estado. */
    @Test
    void playMoveIllegalReturnsIllegalAndKeepsState() {
        Game game = playingGame(twoMovesChallenge(), 3);
        Board before = game.getCurrentBoard();
        assertEquals(Game.MoveResult.ILLEGAL, game.playMove(new Move(A1, C3)));
        assertEquals(before, game.getCurrentBoard());
        assertTrue(game.getMovesPlayed().isEmpty());
        assertEquals(Game.Phase.PLAYING, game.getPhase());
    }

    /** Caja negra, partición equivalente: mover desde una casilla vacía es ilegal. */
    @Test
    void playMoveFromEmptySquareReturnsIllegal() {
        Game game = playingGame(twoMovesChallenge(), 3);
        assertEquals(Game.MoveResult.ILLEGAL, game.playMove(new Move(A2, A3)));
    }

    /** Path coverage, camino 2: la jugada cumple el objetivo, GOAL_REACHED y fin de ronda. */
    @Test
    void playMoveReachingGoalReturnsGoalReached() {
        Game game = playingGame(oneMoveChallenge(), 3);
        assertEquals(Game.MoveResult.GOAL_REACHED, game.playMove(new Move(A1, A3)));
        assertEquals(Game.Phase.FINISHED, game.getPhase());
    }

    // ---------- playMove (versión 3: sin movimientos, estado y contrato) ----------

    /** Path coverage, camino 3: se agota la estimación sin cumplir el objetivo. */
    @Test
    void playMoveExhaustingEstimateReturnsOutOfMoves() {
        Game game = playingGame(twoMovesChallenge(), 1);
        assertEquals(Game.MoveResult.OUT_OF_MOVES, game.playMove(new Move(A1, C1)));
        assertEquals(Game.Phase.FINISHED, game.getPhase());
    }

    /** Caja negra, valor límite: con una jugada de margen todavía devuelve OK. */
    @Test
    void playMoveWithOneMoveLeftReturnsOk() {
        Game game = playingGame(twoMovesChallenge(), 2);
        assertEquals(Game.MoveResult.OK, game.playMove(new Move(A1, C1)));
    }

    /** Caja negra, valor límite: cumplir el objetivo en la última jugada es GOAL_REACHED. */
    @Test
    void playMoveGoalOnLastAllowedMoveIsGoalReached() {
        Game game = playingGame(twoMovesChallenge(), 2);
        game.playMove(new Move(A1, C1));
        assertEquals(Game.MoveResult.GOAL_REACHED, game.playMove(new Move(C1, C3)));
    }

    /** Caja negra, partición equivalente: no se puede jugar fuera de la fase PLAYING. */
    @Test
    void playMoveOutsidePlayingPhaseIsRejected() {
        Game game = gameWith(twoMovesChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertThrows(IllegalStateException.class, () -> game.playMove(new Move(A1, C1)));
    }

    /** Contrato, precondición: el movimiento no puede ser nulo. */
    @Test
    void playMoveNullMoveViolatesPrecondition() {
        Game game = playingGame(twoMovesChallenge(), 3);
        assertThrows(AssertionError.class, () -> game.playMove(null));
    }

    // ---------- Resultado de la ronda (versión 1) ----------

    /** Caja negra, partición equivalente: resuelto con la estimación óptima es PERFECT. */
    @Test
    void solvingWithOptimalEstimateIsPerfect() {
        Game game = playingGame(oneMoveChallenge(), 1);
        game.playMove(new Move(A1, A3));
        assertEquals(Game.Outcome.PERFECT, game.getLastOutcome());
        assertEquals(1, game.getScore());
        assertEquals(1, game.getRounds());
    }

    // ---------- Resultado de la ronda (versión 2: resto de resultados) ----------

    /** Caja negra, partición equivalente: resuelto con estimación mayor no da punto. */
    @Test
    void solvingWithLargerEstimateIsNotOptimal() {
        Game game = playingGame(oneMoveChallenge(), 3);
        game.playMove(new Move(A1, A3));
        assertEquals(Game.Outcome.SOLVED_NOT_OPTIMAL, game.getLastOutcome());
        assertEquals(0, game.getScore());
        assertEquals(1, game.getRounds());
    }

    /** Caja negra, partición equivalente: quedarse sin jugadas es FAILED. */
    @Test
    void runningOutOfMovesFails() {
        Game game = playingGame(twoMovesChallenge(), 1);
        game.playMove(new Move(A1, C1));
        assertEquals(Game.Outcome.FAILED, game.getLastOutcome());
        assertEquals(0, game.getScore());
        assertEquals(1, game.getRounds());
    }

    /** Caja negra: las rondas se acumulan pero solo las PERFECT puntúan. */
    @Test
    void roundsAccumulateButOnlyPerfectScores() {
        Game game = playingGame(oneMoveChallenge(), 1);
        game.playMove(new Move(A1, A3));
        game.startNewChallenge(Difficulty.EASY);
        game.declareEstimate(3);
        game.playMove(new Move(A1, A3));
        assertEquals(2, game.getRounds());
        assertEquals(1, game.getScore());
    }

    // ---------- undo (versión 1: deshacer la única jugada) ----------

    /** Loop testing, 0 iteraciones: al deshacer la única jugada vuelve al tablero inicial. */
    @Test
    void undoOnlyMoveRestoresInitialBoard() {
        Challenge challenge = twoMovesChallenge();
        Game game = playingGame(challenge, 5);
        game.playMove(new Move(A1, A2));
        assertTrue(game.undo());
        assertEquals(challenge.board(), game.getCurrentBoard());
        assertTrue(game.getMovesPlayed().isEmpty());
    }

    // ---------- undo (versión 2: cuándo no se puede deshacer) ----------

    /** Decision/condition, C2 verdadera: en fase PLAYING pero sin jugadas. */
    @Test
    void undoWithoutMovesReturnsFalse() {
        assertFalse(playingGame(twoMovesChallenge(), 5).undo());
    }

    /** Decision/condition, C1 verdadera: antes de estimar. */
    @Test
    void undoBeforeEstimateReturnsFalse() {
        Game game = gameWith(twoMovesChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertFalse(game.undo());
    }

    /** Decision/condition, C1 verdadera: con la ronda ya terminada. */
    @Test
    void undoAfterRoundFinishedReturnsFalse() {
        Game game = playingGame(oneMoveChallenge(), 3);
        game.playMove(new Move(A1, A3));
        assertFalse(game.undo());
        assertEquals(1, game.getMovesPlayed().size());
    }

    // ---------- undo (versión 3: reproducción de las jugadas restantes) ----------

    /** Loop testing, 1 iteración: al deshacer la 2.ª jugada se reproduce la 1.ª. */
    @Test
    void undoSecondMoveReplaysOneMove() {
        Game game = playingGame(twoMovesChallenge(), 5);
        shuttle(game, 2);
        assertTrue(game.undo());
        assertEquals(PieceType.ROOK, game.getCurrentBoard().pieceAt(A2));
        assertEquals(1, game.getMovesPlayed().size());
    }

    /** Loop testing, 2 iteraciones: al deshacer la 3.ª jugada se reproducen 2. */
    @Test
    void undoThirdMoveReplaysTwoMoves() {
        Game game = playingGame(twoMovesChallenge(), 5);
        game.playMove(new Move(A1, A2));
        game.playMove(new Move(A2, A3));
        game.playMove(new Move(A3, A2));
        assertTrue(game.undo());
        assertEquals(PieceType.ROOK, game.getCurrentBoard().pieceAt(A3));
        assertEquals(2, game.getMovesPlayed().size());
    }

    /** Loop testing, n iteraciones (n = 5): al deshacer la 6.ª jugada se reproducen 5. */
    @Test
    void undoSixthMoveReplaysFiveMoves() {
        Game game = playingGame(twoMovesChallenge(), 10);
        shuttle(game, 6);
        assertTrue(game.undo());
        assertEquals(PieceType.ROOK, game.getCurrentBoard().pieceAt(A2));
        assertEquals(5, game.getMovesPlayed().size());
    }

    // ---------- resetAttempt (versión 1) ----------

    /** Caja negra: tras varias jugadas vuelve al tablero inicial y conserva la estimación. */
    @Test
    void resetAttemptRestoresInitialBoardKeepingEstimate() {
        Challenge challenge = twoMovesChallenge();
        Game game = playingGame(challenge, 5);
        shuttle(game, 3);
        assertTrue(game.resetAttempt());
        assertEquals(challenge.board(), game.getCurrentBoard());
        assertTrue(game.getMovesPlayed().isEmpty());
        assertEquals(5, game.getEstimate());
        assertEquals(Game.Phase.PLAYING, game.getPhase());
    }

    // ---------- resetAttempt (versión 2: fases en las que no se puede) ----------

    /** Caja negra, partición equivalente: antes de estimar no se puede reiniciar. */
    @Test
    void resetAttemptBeforeEstimateReturnsFalse() {
        Game game = gameWith(twoMovesChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertFalse(game.resetAttempt());
    }

    /** Caja negra, partición equivalente: con la ronda terminada no se puede reiniciar. */
    @Test
    void resetAttemptAfterRoundFinishedReturnsFalse() {
        Game game = playingGame(oneMoveChallenge(), 3);
        game.playMove(new Move(A1, A3));
        assertFalse(game.resetAttempt());
        assertEquals(1, game.getMovesPlayed().size());
    }

    // ---------- giveUp (versión 1) ----------

    /** Caja negra: rendirse durante la partida cuenta una ronda fallida. */
    @Test
    void giveUpWhilePlayingFailsTheRound() {
        Game game = playingGame(oneMoveChallenge(), 2);
        assertTrue(game.giveUp());
        assertEquals(Game.Phase.FINISHED, game.getPhase());
        assertEquals(Game.Outcome.FAILED, game.getLastOutcome());
        assertEquals(1, game.getRounds());
        assertEquals(0, game.getScore());
    }

    // ---------- giveUp (versión 2: fases límite) ----------

    /** Caja negra, partición equivalente: con la ronda terminada no se puede rendir. */
    @Test
    void giveUpWhenFinishedReturnsFalse() {
        Game game = playingGame(oneMoveChallenge(), 2);
        game.giveUp();
        assertFalse(game.giveUp());
        assertEquals(1, game.getRounds());
    }

    /** Caja negra, partición equivalente: antes de estimar también se puede rendir. */
    @Test
    void giveUpBeforeEstimateIsAllowed() {
        Game game = gameWith(oneMoveChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertTrue(game.giveUp());
        assertEquals(Game.Outcome.FAILED, game.getLastOutcome());
    }

    /** Caja negra, valor límite: sin ningún reto iniciado no hay nada a lo que rendirse. */
    @Test
    void giveUpBeforeAnyChallengeReturnsFalse() {
        assertFalse(gameWith(oneMoveChallenge()).giveUp());
    }

    // ---------- hint (versión 1) ----------

    /** Doble a mano de Solver: la pista es la primera jugada de su solución. */
    @Test
    void hintReturnsFirstMoveOfSolverSolution() {
        Move first = new Move(A1, C1);
        StubSolver solver = new StubSolver(Optional.of(List.of(first, new Move(C1, C3))));
        Challenge challenge = twoMovesChallenge();
        Game game = new Game(new StubChallengeSource(challenge), solver);
        game.startNewChallenge(Difficulty.EASY);
        game.declareEstimate(3);
        assertEquals(Optional.of(first), game.hint());
        assertEquals(1, solver.calls());
        assertEquals(challenge.board(), solver.lastBoard());
        assertSame(challenge.goal(), solver.lastGoal());
    }

    // ---------- hint (versión 2: sin pista, posición actual y estado) ----------

    /** Caja negra, partición equivalente: si el solver no encuentra solución, no hay pista. */
    @Test
    void hintWithoutSolutionReturnsEmpty() {
        assertTrue(playingGame(twoMovesChallenge(), 3).hint().isEmpty());
    }

    /** Caja negra, valor límite: una solución vacía (ya resuelto) tampoco da pista. */
    @Test
    void hintWithEmptySolutionReturnsEmpty() {
        StubSolver solver = new StubSolver(Optional.of(List.of()));
        Game game = new Game(new StubChallengeSource(twoMovesChallenge()), solver);
        game.startNewChallenge(Difficulty.EASY);
        game.declareEstimate(3);
        assertTrue(game.hint().isEmpty());
    }

    /** Caja negra: la pista se calcula desde la posición actual, no desde la inicial. */
    @Test
    void hintSolvesFromCurrentBoard() {
        StubSolver solver = new StubSolver(Optional.of(List.of(new Move(C1, C3))));
        Game game = new Game(new StubChallengeSource(twoMovesChallenge()), solver);
        game.startNewChallenge(Difficulty.EASY);
        game.declareEstimate(3);
        game.playMove(new Move(A1, C1));
        game.hint();
        assertEquals(game.getCurrentBoard(), solver.lastBoard());
    }

    /** Caja negra, partición equivalente: fuera de la fase PLAYING no hay pistas. */
    @Test
    void hintOutsidePlayingPhaseIsRejected() {
        Game game = gameWith(twoMovesChallenge());
        game.startNewChallenge(Difficulty.EASY);
        assertThrows(IllegalStateException.class, game::hint);
    }
}