package royalstudy.model.view;

import royalstudy.model.Game;

/**
 * Contrato de la vista. El controlador solo conoce esta interfaz, así que se puede
 * sustituir la consola por Swing o JavaFX sin tocar controlador ni modelo.
 */
public interface GameView {

    void showWelcome();

    void showHelp();

    /** Dibuja el estado actual de la partida (objetivo, tablero, movimientos...). */
    void render(Game game);

    /** Muestra el resultado de la ronda que acaba de terminar. */
    void showOutcome(Game game);

    void showMessage(String message);

    void showError(String message);

    void showGoodbye();

    /** Pide una línea al usuario. Devuelve null si ya no hay más entrada. */
    String readInput(String prompt);
}
