package royalstudy.controller;

import java.util.Locale;
import java.util.Optional;
import royalstudy.model.Difficulty;
import royalstudy.model.Game;
import royalstudy.model.Move;
import royalstudy.model.Position;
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
            case "new", "n", "nuevo" -> newChallenge(parts);
            case "est", "e" -> declareEstimate(parts);
            case "undo", "u" -> undo();
            case "reset", "r" -> reset();
            case "hint", "pista" -> hint();
            case "giveup", "g", "rendirse" -> giveUp();
            default -> tryMove(parts);
        }
        return true;
    }

    private void newChallenge(String[] parts) {
        if (parts.length > 1) {
            Optional<Difficulty> parsed = Difficulty.parse(parts[1]);
            if (parsed.isEmpty()) {
                view.showError("Dificultad desconocida. Usa f (fácil), m (medio) o d (difícil).");
                return;
            }
            difficulty = parsed.get();
        }
        view.showMessage("Generando reto (" + difficulty.label() + ")...");
        game.startNewChallenge(difficulty);
        view.render(game);
    }

    private void declareEstimate(String[] parts) {
        if (game.getPhase() != Game.Phase.AWAITING_ESTIMATE) {
            view.showError("Ya has estimado este reto. Usa 'new' para uno nuevo.");
            return;
        }
        if (parts.length < 2) {
            view.showError("Indica el número: est 3");
            return;
        }
        try {
            game.declareEstimate(Integer.parseInt(parts[1]));
            view.render(game);
        } catch (NumberFormatException e) {
            view.showError("'" + parts[1] + "' no es un número.");
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    private void tryMove(String[] parts) {
        // Acepta "a1 c2", "a1-c2" y "a1c2".
        String text = String.join("", parts).replace("-", "");
        if (text.length() != 4) {
            view.showError("Comando no reconocido. Escribe 'help' para ver la ayuda.");
            return;
        }
        Optional<Position> from = Position.parse(text.substring(0, 2));
        Optional<Position> to = Position.parse(text.substring(2, 4));
        if (from.isEmpty() || to.isEmpty()) {
            view.showError("Comando no reconocido. Escribe 'help' para ver la ayuda.");
            return;
        }
        if (game.getPhase() != Game.Phase.PLAYING) {
            view.showError(game.getPhase() == Game.Phase.AWAITING_ESTIMATE
                    ? "Primero estima los movimientos: est N"
                    : "La ronda ha terminado. Escribe 'new'.");
            return;
        }
        Game.MoveResult result = game.playMove(new Move(from.get(), to.get()));
        switch (result) {
            case ILLEGAL -> view.showError("Movimiento ilegal.");
            case OK -> view.render(game);
            case GOAL_REACHED, OUT_OF_MOVES -> {
                view.render(game);
                view.showOutcome(game);
            }
        }
    }

    private void undo() {
        if (game.undo()) {
            view.render(game);
        } else {
            view.showError("No hay nada que deshacer.");
        }
    }

    private void reset() {
        if (game.resetAttempt()) {
            view.render(game);
        } else {
            view.showError("Solo puedes reiniciar mientras juegas (después de estimar).");
        }
    }

    private void hint() {
        if (game.getPhase() != Game.Phase.PLAYING) {
            view.showError("Las pistas están disponibles después de estimar.");
            return;
        }
        game.hint().ifPresentOrElse(
                move -> view.showMessage("Pista: " + move),
                () -> view.showError("Desde aquí no hay solución. Prueba 'undo' o 'reset'."));
    }

    private void giveUp() {
        if (game.giveUp()) {
            view.render(game);
            view.showOutcome(game);
        } else {
            view.showError("No hay ronda en curso.");
        }
    }
}
