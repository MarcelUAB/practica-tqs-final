package royalstudy.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.stubbing.OngoingStubbing;
import royalstudy.model.Difficulty;
import royalstudy.model.Game;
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
}
