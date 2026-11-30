package royalstudy;

import java.util.Random;
import royalstudy.controller.GameController;
import royalstudy.model.BfsSolver;
import royalstudy.model.ChallengeGenerator;
import royalstudy.model.Game;
import royalstudy.model.Solver;
import royalstudy.view.ConsoleView;
import royalstudy.view.GameView;

/** Punto de entrada: crea modelo, vista y controlador y los conecta. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Solver solver = new BfsSolver();
        Game game = new Game(new ChallengeGenerator(new Random(), solver), solver);
        GameView view = new ConsoleView(System.in, System.out);
        new GameController(game, view).run();
    }
}