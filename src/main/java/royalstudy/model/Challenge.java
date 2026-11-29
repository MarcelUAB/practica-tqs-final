package royalstudy.model;

import java.util.List;

/** Un reto: posición inicial, objetivo y una solución óptima. */
public record Challenge(Board board, Goal goal, List<Move> optimalSolution) {

    /** Mínimo de movimientos necesarios para resolver el reto. */
    public int optimalMoves() {
        return optimalSolution.size();
    }
}