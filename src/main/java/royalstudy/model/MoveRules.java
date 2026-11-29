package royalstudy.model;

import java.util.ArrayList;
import java.util.List;

/** Reglas de movimiento: en este solitario cualquier pieza puede capturar a otra. */
public final class MoveRules {

    private MoveRules() {
    }

    public static List<Move> legalMovesFrom(Board board, Position from) {
        return List.of();
    }
}
