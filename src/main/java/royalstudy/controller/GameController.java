package royalstudy.controller;

import java.util.Locale;
import royalstudy.model.Difficulty;
import royalstudy.model.Game;
import royalstudy.view.GameView;

/** Interpreta lo que escribe el usuario, actúa sobre el modelo y pide a la vista que muestre. */
public final class GameController {

    private final Game game;
    private final GameView view;
    private Difficulty difficulty = Difficulty.EASY;

    public GameController(Game game, GameView view) {
        this.game = game;
        this.view = view;
    }

    public void run() {
        view.showWelcome();
        view.showHelp();
        game.startNewChallenge(difficulty);
        view.render(game);
        boolean running = true;
        while (running) {
            String line = view.readInput("> ");
            if (line == null) {
                break;
            }
            running = handle(line);
        }
        view.showGoodbye();
    }

    /** @return false si hay que salir del bucle principal. */
    private boolean handle(String line) {
        if (line.isBlank()) {
            return true;
        }
        String[] parts = line.trim().toLowerCase(Locale.ROOT).split("\\s+");
        switch (parts[0]) {
            case "quit", "q", "salir" -> {
                return false;
            }
            case "help", "h", "ayuda" -> view.showHelp();
            default -> view.showError("Comando no reconocido. Escribe 'help' para ver la ayuda.");
        }
        return true;
    }
}
