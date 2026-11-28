package royalstudy.model;

import java.util.Locale;
import java.util.Optional;

/** Dificultad según el mínimo de movimientos necesarios para resolver el reto. */
public enum Difficulty {
    EASY("Fácil", 1, 2),
    MEDIUM("Medio", 3, 3),
    HARD("Difícil", 4, Integer.MAX_VALUE);

    private final String label;
    private final int minMoves;
    private final int maxMoves;

    Difficulty(String label, int minMoves, int maxMoves) {
        this.label = label;
        this.minMoves = minMoves;
        this.maxMoves = maxMoves;
    }

    /** Nombre que se muestra al jugador. */
    public String label() {
        return label;
    }

    /** Indica si ese número de movimientos entra en el rango (extremos incluidos). */
    public boolean accepts(int moves) {
        return moves >= minMoves && moves <= maxMoves;
    }

    /** 0 si el número de movimientos entra en el rango; si no, lo lejos que queda. */
    public int distance(int moves) {
        if (moves < minMoves) {
            return minMoves - moves;
        }
        return Math.max(0, moves - maxMoves);
    }

    /** Interpreta el nombre o alias de una dificultad, sin distinguir mayúsculas; null da vacío. */
    public static Optional<Difficulty> parse(String text) {
        if (text == null) {
            return Optional.empty();
        }
        return switch (text.toLowerCase(Locale.ROOT)) {
            case "easy", "facil", "fácil", "f", "e" -> Optional.of(EASY);
            case "medium", "medio", "m" -> Optional.of(MEDIUM);
            case "hard", "dificil", "difícil", "d", "h" -> Optional.of(HARD);
            default -> Optional.empty();
        };
    }
}
