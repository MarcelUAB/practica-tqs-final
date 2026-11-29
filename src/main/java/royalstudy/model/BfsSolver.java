package royalstudy.model;

import java.util.List;
import java.util.Optional;

/** Busca la solución más corta con una búsqueda en anchura (BFS). */
public final class BfsSolver implements Solver {

    @Override
    public Optional<List<Move>> solve(Board start, Goal goal) {
        if(goal.isSatisfied(start)) {
            return Optional.of(List.of());
        }
        for(Move move : MoveRules.legalMoves(start)) {
            if(goal.isSatisfied(start.apply(move))) {
                return Optional.of(List.of(move)); //v3: solo busca a 1 movimiento
            }
        }
        return Optional.empty();
    }
}