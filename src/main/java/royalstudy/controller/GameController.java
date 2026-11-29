package royalstudy.controller;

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
        view.showGoodbye();
    }
}
