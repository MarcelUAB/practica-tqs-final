package royalstudy.model;

/** Objetivo de un reto. Para añadir tipos nuevos basta con implementar esta interfaz. */
public interface Goal {

    /** Indica si el tablero cumple el objetivo. */
    boolean isSatisfied(Board board);

    /** Texto del objetivo que se muestra al jugador. */
    String describe();
}
