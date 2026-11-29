package royalstudy.model;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

/** Tests del tablero 3x3 inmutable. */
class BoardTest {
    private static final Position A1 = new Position(0, 0);
    private static final Position B2 = new Position(1, 1);
    private static final Position C3 = new Position(2, 2);
    private static final Position A3 = new Position(2, 0);
    private static final Position C1 = new Position(0, 2);

    // ---------- empty / pieceAt / isEmpty (versión 1) ----------

    /** Caja negra, partición equivalente: en un tablero vacío no hay pieza en la casilla. */
    @Test
    void emptyBoardHasNoPieceAtSquare() {
        assertNull(Board.empty().pieceAt(B2));
    }

    /** Caja negra, valor límite: la casilla de la esquina de un tablero vacío está vacía. */
    @Test
    void emptyBoardCornerSquareIsEmpty() {
        assertTrue(Board.empty().isEmpty(A1));
    }

    // ---------- pieceAt / isEmpty (versión 2: contrato) ----------

    /** Contrato, precondición, valor frontera: fila 3 (primer valor fuera del tablero). */
    @Test
    void pieceAtOutsideBoardViolatesPrecondition() {
        Board board = Board.empty();
        assertThrows(AssertionError.class, () -> board.pieceAt(new Position(3, 0)));
    }

    /** Contrato, precondición, valor frontera: columna -1 (primer valor fuera). */
    @Test
    void isEmptyOutsideBoardViolatesPrecondition() {
        Board board = Board.empty();
        assertThrows(AssertionError.class, () -> board.isEmpty(new Position(0, -1)));
    }
}
