package royalstudy.model;

/** Objetivo de un reto. */
public interface Goal {

    /** Indica si el tablero cumple el objetivo. */
    boolean isSatisfied(Board board);
}
