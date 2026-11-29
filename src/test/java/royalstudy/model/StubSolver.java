package royalstudy.model;

import java.util.List;
import java.util.Optional;

/** Doble de prueba hecho a mano: devuelve una solución fija y registra la última consulta. */
class StubSolver implements Solver {

    private final Optional<List<Move>> answer;
    private int calls;
    private Board lastBoard;
    private Goal lastGoal;

    StubSolver(Optional<List<Move>> answer) {
        this.answer = answer;
    }

    @Override
    public Optional<List<Move>> solve(Board start, Goal goal) {
        calls++;
        lastBoard = start;
        lastGoal = goal;
        return answer;
    }

    int calls() {
        return calls;
    }

    Board lastBoard() {
        return lastBoard;
    }

    Goal lastGoal() {
        return lastGoal;
    }
}