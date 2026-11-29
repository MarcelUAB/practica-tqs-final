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

    // Rey en el centro: las 8 casillas, aunque haya una pieza que capturar.
    @Test
    void kingInCentreHasEightMoves() {
        Board board = with(PieceType.KING, B2).withPiece(A1, PieceType.ROOK);
        assertEquals(8, targets(board, B2).size());
        assertTrue(targets(board, B2).contains("a1"));
    }

    // Valor frontera: en la esquina no se puede salir del tablero.
    @Test
    void kingInCornerStaysInside() {
        assertEquals(Set.of("a2", "b1", "b2"), targets(with(PieceType.KING, A1), A1));
    }

    // Caballo: desde la esquina dos saltos; desde el centro ninguno (límite 0).
    @Test
    void knightJumps() {
        assertEquals(Set.of("b3", "c2"), targets(with(PieceType.KNIGHT, A1), A1));
        assertEquals(Set.of(), targets(with(PieceType.KNIGHT, B2), B2));
    }
}
