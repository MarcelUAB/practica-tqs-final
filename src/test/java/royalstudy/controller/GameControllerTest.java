package royalstudy.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.stubbing.OngoingStubbing;
import royalstudy.model.Difficulty;
import royalstudy.model.Game;
import royalstudy.model.Move;
import royalstudy.model.Position;
import royalstudy.view.GameView;

/** Tests de GameController con mock objects de Mockito. */
class GameControllerTest {

    private final Game game = mock(Game.class);
    private final GameView view = mock(GameView.class);

    /** Simula lo que escribe el usuario; después la entrada se agota (null). */
    private void run(String... lines) {
        OngoingStubbing<String> input = when(view.readInput("> "));
        for (String line : lines) {
            input = input.thenReturn(line);
        }
        input.thenReturn((String) null);
        new GameController(game, view).run();
    }

    private void phase(Game.Phase phase) {
        when(game.getPhase()).thenReturn(phase);
    }

    // Bienvenida, reto EASY y primer dibujo.
    @Test
    void runStartsEasyGame() {
        run();
        InOrder order = inOrder(view, game);
        order.verify(view).showWelcome();
        order.verify(view).showHelp();
        order.verify(game).startNewChallenge(Difficulty.EASY);
        order.verify(view).render(game);
        order.verify(view).showGoodbye();
    }

    // Valor límite: entrada agotada (null) termina el bucle.
    @Test
    void nullInputEndsLoop() {
        run("", "xyz");
        verify(view, times(3)).readInput("> ");
        verify(view).showError(anyString());
        verify(view).showGoodbye();
    }

    // Data driven: los tres alias de salida no leen más líneas.
    @ParameterizedTest
    @ValueSource(strings = {"quit", "q", "salir"})
    void quitAliases(String command) {
        run(command, "help");
        verify(view).readInput("> ");
        verify(view).showGoodbye();
    }

    // help se muestra al arrancar y otra vez al pedirla.
    @ParameterizedTest
    @ValueSource(strings = {"help", "h", "ayuda"})
    void helpAliases(String command) {
        run(command);
        verify(view, times(2)).showHelp();
        verify(view, never()).showError(anyString());
    }

    // Particiones válidas f, m, d.
    @ParameterizedTest
    @CsvSource({"new m, MEDIUM", "new d, HARD", "n m, MEDIUM"})
    void newWithDifficulty(String command, Difficulty expected) {
        run(command);
        verify(game).startNewChallenge(expected);
    }

    // "new f" vuelve a fácil y "new" sin argumento mantiene la última.
    @Test
    void newRemembersDifficulty() {
        run("new d", "new", "nuevo f");
        verify(game, times(2)).startNewChallenge(Difficulty.HARD);
        verify(game, times(2)).startNewChallenge(Difficulty.EASY);
    }

    // Partición no válida: se avisa y no se genera otro reto.
    @Test
    void newWithUnknownDifficulty() {
        run("new x");
        verify(view).showError(anyString());
        verify(game).startNewChallenge(Difficulty.EASY);
    }

    // Partición válida.
    @Test
    void validEstimate() {
        phase(Game.Phase.AWAITING_ESTIMATE);
        run("est 3");
        verify(game).declareEstimate(3);
        verify(view, times(2)).render(game);
    }

    // Error 1: ya se había estimado.
    @Test
    void estimateTwice() {
        phase(Game.Phase.PLAYING);
        run("est 3");
        verify(view).showError("Ya has estimado este reto. Usa 'new' para uno nuevo.");
        verify(game, never()).declareEstimate(anyInt());
    }

    // Errores 2 y 3: falta el número o no es un número.
    @Test
    void estimateWithoutNumber() {
        phase(Game.Phase.AWAITING_ESTIMATE);
        run("est", "est dos");
        verify(view).showError("Indica el número: est 3");
        verify(view).showError("'dos' no es un número.");
        verify(game, never()).declareEstimate(anyInt());
    }

    // Error 4, valor límite 0: el modelo lo rechaza y se muestra su mensaje.
    @Test
    void estimateRejectedByModel() {
        phase(Game.Phase.AWAITING_ESTIMATE);
        doThrow(new IllegalArgumentException("minimo 1")).when(game).declareEstimate(0);
        run("est 0");
        verify(view).showError("minimo 1");
    }

    // Data driven: los tres formatos producen el mismo movimiento.
    @ParameterizedTest
    @ValueSource(strings = {"a1 c2", "a1-c2", "a1c2"})
    void moveFormats(String command) {
        phase(Game.Phase.PLAYING);
        when(game.playMove(any())).thenReturn(Game.MoveResult.OK);
        run(command);
        verify(game).playMove(new Move(new Position(0, 0), new Position(1, 2)));
    }

    // Particiones no válidas: longitud, casilla de origen y de destino fuera.
    @ParameterizedTest
    @ValueSource(strings = {"hola mundo", "d1 a1", "a1 a4"})
    void invalidMoveText(String command) {
        phase(Game.Phase.PLAYING);
        run(command);
        verify(view).showError("Comando no reconocido. Escribe 'help' para ver la ayuda.");
        verify(game, never()).playMove(any());
    }

    // Condition coverage de la fase: antes de estimar y con la ronda terminada.
    @ParameterizedTest
    @CsvSource({
        "AWAITING_ESTIMATE, Primero estima los movimientos: est N",
        "FINISHED, La ronda ha terminado. Escribe 'new'."
    })
    void moveInWrongPhase(Game.Phase current, String error) {
        phase(current);
        run("a1 a2");
        verify(view).showError(error);
        verify(game, never()).playMove(any());
    }

    // ILLEGAL: error y no se redibuja.
    @Test
    void illegalMove() {
        phase(Game.Phase.PLAYING);
        when(game.playMove(any())).thenReturn(Game.MoveResult.ILLEGAL);
        run("a1 a2");
        verify(view).showError("Movimiento ilegal.");
        verify(view).render(game);
    }

    // OK: se redibuja sin mostrar resultado.
    @Test
    void okMove() {
        phase(Game.Phase.PLAYING);
        when(game.playMove(any())).thenReturn(Game.MoveResult.OK);
        run("a1 a2");
        verify(view, times(2)).render(game);
        verify(view, never()).showOutcome(game);
    }

    // GOAL_REACHED y OUT_OF_MOVES: se redibuja y se muestra el resultado.
    @ParameterizedTest
    @CsvSource({"GOAL_REACHED", "OUT_OF_MOVES"})
    void finishingMove(Game.MoveResult result) {
        phase(Game.Phase.PLAYING);
        when(game.playMove(any())).thenReturn(result);
        run("a1 a2");
        verify(view, times(2)).render(game);
        verify(view).showOutcome(game);
    }

    // Caso correcto: redibuja.
    @Test
    void undo() {
        when(game.undo()).thenReturn(true);
        run("undo", "u");
        verify(game, times(2)).undo();
        verify(view, times(3)).render(game);
    }

    // Caso de error.
    @Test
    void undoNothing() {
        run("undo");
        verify(view).showError("No hay nada que deshacer.");
    }

    // Caso correcto.
    @Test
    void reset() {
        when(game.resetAttempt()).thenReturn(true);
        run("reset", "r");
        verify(game, times(2)).resetAttempt();
        verify(view, times(3)).render(game);
    }

    // Caso de error.
    @Test
    void resetNotAllowed() {
        run("reset");
        verify(view).showError("Solo puedes reiniciar mientras juegas (después de estimar).");
    }

    // Caso correcto.
    @Test
    void hint() {
        phase(Game.Phase.PLAYING);
        Move move = new Move(new Position(0, 0), new Position(1, 1));
        when(game.hint()).thenReturn(Optional.of(move));
        run("hint");
        verify(view).showMessage("Pista: a1-b2");
    }

    // Caso de error: fuera de la fase de juego no se consulta el modelo.
    @Test
    void hintInWrongPhase() {
        phase(Game.Phase.AWAITING_ESTIMATE);
        run("pista");
        verify(view).showError("Las pistas están disponibles después de estimar.");
        verify(game, never()).hint();
    }

    // Caso de error: no queda solución desde la posición actual.
    @Test
    void hintWithoutSolution() {
        phase(Game.Phase.PLAYING);
        when(game.hint()).thenReturn(Optional.empty());
        run("hint");
        verify(view).showError("Desde aquí no hay solución. Prueba 'undo' o 'reset'.");
    }

    // Caso correcto: muestra el resultado.
    @ParameterizedTest
    @ValueSource(strings = {"giveup", "g", "rendirse"})
    void giveUp(String command) {
        when(game.giveUp()).thenReturn(true);
        run(command);
        verify(view).showOutcome(game);
    }

    // Caso de error.
    @Test
    void giveUpWithoutRound() {
        run("giveup");
        verify(view).showError("No hay ronda en curso.");
        verify(view, never()).showOutcome(game);
    }
}
