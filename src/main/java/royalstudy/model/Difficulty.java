package royalstudy.model;

/** Dificultad según el mínimo de movimientos necesarios para resolver el reto. */
public enum Difficulty {
    EASY;

    /** Indica si ese número de movimientos entra en la dificultad. */
    public boolean accepts(int moves) {
        return moves <= 2;
    }
}
