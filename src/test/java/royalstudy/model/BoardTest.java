package royalstudy.model;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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

    // ---------- withPiece (versión 1: colocar una pieza) ----------

    /** Caja negra, partición equivalente: colocar una pieza en una casilla vacía. */
    @Test
    void withPiecePlacesPieceOnSquare() {
        Board board = Board.empty().withPiece(B2, PieceType.KING);
        assertEquals(PieceType.KING, board.pieceAt(B2));
        assertFalse(board.isEmpty(B2));
    }

    // ---------- withPiece (versión 2: conservar piezas e inmutabilidad) ----------

    /** Caja negra, partición equivalente: una segunda pieza conserva la primera. */
    @Test
    void withPieceKeepsOtherPieces() {
        Board board = Board.empty()
                .withPiece(A1, PieceType.ROOK)
                .withPiece(C3, PieceType.QUEEN);
        assertEquals(PieceType.ROOK, board.pieceAt(A1));
        assertEquals(PieceType.QUEEN, board.pieceAt(C3));
    }

    /** Inmutabilidad: el tablero original no se modifica. */
    @Test
    void withPieceDoesNotModifyOriginalBoard() {
        Board original = Board.empty();
        original.withPiece(A1, PieceType.ROOK);
        assertTrue(original.isEmpty(A1));
    }

    /** Caja negra, partición equivalente: colocar sobre una casilla ocupada la sustituye. */
    @Test
    void withPieceReplacesPieceOnOccupiedSquare() {
        Board board = Board.empty()
                .withPiece(B2, PieceType.KING)
                .withPiece(B2, PieceType.QUEEN);
        assertEquals(PieceType.QUEEN, board.pieceAt(B2));
    }

    // ---------- withPiece (versión 3: contrato) ----------

    /** Contrato, precondición: no se puede colocar una pieza fuera del tablero. */
    @Test
    void withPieceOutsideBoardViolatesPrecondition() {
        Board board = Board.empty();
        assertThrows(AssertionError.class,
                () -> board.withPiece(new Position(3, 3), PieceType.KING));
    }

    /** Contrato, precondición: el tipo de pieza no puede ser nulo. */
    @Test
    void withPieceNullTypeViolatesPrecondition() {
        Board board = Board.empty();
        assertThrows(AssertionError.class, () -> board.withPiece(A1, null));
    }

    // ---------- pieceCount (versión 1: tablero vacío) ----------

    /** Caja negra, valor límite inferior: un tablero vacío tiene 0 piezas. */
    @Test
    void pieceCountEmptyBoardIsZero() {
        assertEquals(0, Board.empty().pieceCount());
    }

    // ---------- pieceCount (versión 2: tableros con piezas) ----------

    /** Caja negra, partición equivalente: 1 pieza (límite inferior) y 3 piezas (medio). */
    @Test
    void pieceCountCountsPlacedPieces() {
        Board one = Board.empty().withPiece(A1, PieceType.KING);
        assertEquals(1, one.pieceCount());
        Board three = one.withPiece(B2, PieceType.QUEEN).withPiece(C3, PieceType.ROOK);
        assertEquals(3, three.pieceCount());
    }

    /** Caja negra, valor límite superior: todos los tipos de pieza (5) en el tablero. */
    @Test
    void pieceCountAllPieceTypesIsFive() {
        Board board = Board.empty();
        int i = 0;
        for (PieceType type : PieceType.values()) {
            board = board.withPiece(Position.fromIndex(i++), type);
        }
        assertEquals(PieceType.values().length, board.pieceCount());
    }

    // ---------- find (v1) ----------

    /** Caja negra, partición equivalente: la pieza está en el tablero. */
    @Test
    void findPlacedPieceReturnsItsSquare() {
        Board board = Board.empty().withPiece(B2, PieceType.KING);
        assertEquals(Optional.of(B2), board.find(PieceType.KING));
    }

    // ---------- find (versión 2: otras casillas y ausencia) ----------

    /** Caja negra, partición equivalente: la pieza está en otras casillas (esquinas). */
    @Test
    void findPieceInOtherSquares() {
        Board board = Board.empty()
                .withPiece(C1, PieceType.ROOK)
                .withPiece(A3, PieceType.BISHOP);
        assertEquals(Optional.of(C1), board.find(PieceType.ROOK));
        assertEquals(Optional.of(A3), board.find(PieceType.BISHOP));
    }

    /** Caja negra, partición equivalente: la pieza no está en el tablero. */
    @Test
    void findAbsentPieceReturnsEmpty() {
        Board board = Board.empty().withPiece(B2, PieceType.KING);
        assertTrue(board.find(PieceType.QUEEN).isEmpty());
    }

    /** Caja negra, valor límite: tablero vacío. */
    @Test
    void findOnEmptyBoardReturnsEmpty() {
        assertTrue(Board.empty().find(PieceType.KING).isEmpty());
    }

    // ---------- find (versión 3: contrato) ----------

    /** Contrato, precondición: el tipo de pieza buscado no puede ser nulo. */
    @Test
    void findNullTypeViolatesPrecondition() {
        Board board = Board.empty();
        assertThrows(AssertionError.class, () -> board.find(null));
    }

    // ---------- pieces (versión 1) ----------

    /** Caja negra, partición equivalente: una sola pieza. */
    @Test
    void piecesWithOnePieceHasOneEntry() {
        Board board = Board.empty().withPiece(B2, PieceType.KING);
        assertEquals(Map.of(B2, PieceType.KING), board.pieces());
    }

    // ---------- pieces (versión 2: vacío y orden) ----------

    /** Caja negra, valor límite: un tablero vacío no tiene piezas. */
    @Test
    void piecesOnEmptyBoardIsEmpty() {
        assertTrue(Board.empty().pieces().isEmpty());
    }

    /** Caja negra, partición equivalente: varias piezas, listadas en orden de casilla. */
    @Test
    void piecesAreListedInSquareOrder() {
        Board board = Board.empty()
                .withPiece(C3, PieceType.QUEEN)
                .withPiece(A1, PieceType.ROOK);
        assertEquals(List.of(A1, C3), List.copyOf(board.pieces().keySet()));
        assertEquals(2, board.pieces().size());
    }

    // ---------- apply (versión 1: mover a casilla vacía) ----------

    /** Caja negra, partición equivalente: mover una pieza a una casilla vacía. */
    @Test
    void applyMovesPieceToEmptySquare() {
        Board board = Board.empty().withPiece(A1, PieceType.ROOK);
        Board after = board.apply(new Move(A1, A3));
        assertEquals(PieceType.ROOK, after.pieceAt(A3));
    }

    // ---------- apply (versión 2: origen vacío, captura e inmutabilidad) ----------

    /** Caja negra, partición equivalente: la casilla de origen queda vacía. */
    @Test
    void applyLeavesOriginSquareEmpty() {
        Board after = Board.empty().withPiece(A1, PieceType.ROOK).apply(new Move(A1, A3));
        assertTrue(after.isEmpty(A1));
        assertEquals(1, after.pieceCount());
    }

    /** Caja negra, partición equivalente: mover a una casilla ocupada captura la pieza. */
    @Test
    void applyCaptureRemovesCapturedPiece() {
        Board board = Board.empty()
                .withPiece(A1, PieceType.ROOK)
                .withPiece(A3, PieceType.QUEEN);
        Board after = board.apply(new Move(A1, A3));
        assertEquals(1, after.pieceCount());
        assertEquals(PieceType.ROOK, after.pieceAt(A3));
    }

    /** Inmutabilidad: el tablero original no cambia al aplicar un movimiento. */
    @Test
    void applyDoesNotModifyOriginalBoard() {
        Board board = Board.empty().withPiece(A1, PieceType.ROOK);
        board.apply(new Move(A1, A3));
        assertEquals(PieceType.ROOK, board.pieceAt(A1));
    }

    // ---------- apply (versión 3: contrato) ----------

    /** Contrato, precondición: el origen debe tener una pieza. */
    @Test
    void applyFromEmptySquareViolatesPrecondition() {
        Board board = Board.empty();
        assertThrows(AssertionError.class, () -> board.apply(new Move(A1, A3)));
    }

    /** Contrato, precondición: origen y destino no pueden ser la misma casilla. */
    @Test
    void applyToSameSquareViolatesPrecondition() {
        Board board = Board.empty().withPiece(A1, PieceType.ROOK);
        assertThrows(AssertionError.class, () -> board.apply(new Move(A1, A1)));
    }

    /** Contrato, precondición, valor frontera: destino fuera del tablero (fila 3). */
    @Test
    void applyToOutsideSquareViolatesPrecondition() {
        Board board = Board.empty().withPiece(A1, PieceType.ROOK);
        assertThrows(AssertionError.class,
                () -> board.apply(new Move(A1, new Position(3, 0))));
    }

    // ---------- equals (versión 1) ----------

    /** Caja negra, partición equivalente: mismas piezas, colocadas en distinto orden. */
    @Test
    void equalsSamePiecesAreEqual() {
        Board first = Board.empty()
                .withPiece(A1, PieceType.ROOK)
                .withPiece(C3, PieceType.QUEEN);
        Board second = Board.empty()
                .withPiece(C3, PieceType.QUEEN)
                .withPiece(A1, PieceType.ROOK);
        assertEquals(first, second);
    }

    // ---------- equals / hashCode (versión 2) ----------

    /** Caja negra, partición equivalente: mismo tipo de pieza en distinta casilla. */
    @Test
    void equalsDifferentPiecesAreNotEqual() {
        Board first = Board.empty().withPiece(A1, PieceType.ROOK);
        Board second = Board.empty().withPiece(C3, PieceType.ROOK);
        assertNotEquals(first, second);
    }

    /** Caja negra, partición equivalente: comparar con null y con otro tipo. */
    @Test
    void equalsNullAndOtherTypeAreNotEqual() {
        Board board = Board.empty();
        assertFalse(board.equals(null));
        assertFalse(board.equals("tablero"));
    }

    /** Contrato de equals/hashCode: tableros iguales tienen el mismo hashCode. */
    @Test
    void hashCodeEqualBoardsHaveSameHashCode() {
        Board first = Board.empty().withPiece(A1, PieceType.ROOK);
        Board second = Board.empty().withPiece(A1, PieceType.ROOK);
        assertEquals(first.hashCode(), second.hashCode());
    }
}
