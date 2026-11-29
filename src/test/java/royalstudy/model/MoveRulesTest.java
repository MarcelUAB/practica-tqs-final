package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Tests de MoveRules. */
class MoveRulesTest {

    private static final Position A1 = new Position(0, 0);
    private static final Position B2 = new Position(1, 1);

    private static Board with(PieceType type, Position position) {
        return Board.empty().withPiece(position, type);
    }

    /** Casillas de destino desde una posición, escritas como "a1". */
    private static Set<String> targets(Board board, Position from) {
        return MoveRules.legalMovesFrom(board, from).stream()
                .map(move -> move.to().toString())
                .collect(Collectors.toSet());
    }

    // Partición: casilla sin pieza.
    @Test
    void emptySquareHasNoMoves() {
        assertEquals(List.of(), MoveRules.legalMovesFrom(Board.empty(), A1));
    }
}
