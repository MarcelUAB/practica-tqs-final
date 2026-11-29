package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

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

    // Data driven: número de movimientos desde las 9 casillas.
    @ParameterizedTest
    @CsvSource({
        "0, 0, 3, 2", "0, 1, 5, 2", "0, 2, 3, 2",
        "1, 0, 5, 2", "1, 1, 8, 0", "1, 2, 5, 2",
        "2, 0, 3, 2", "2, 1, 5, 2", "2, 2, 3, 2"
    })
    void stepPieceMoveCounts(int row, int col, int king, int knight) {
        Position from = new Position(row, col);
        assertEquals(king, targets(with(PieceType.KING, from), from).size());
        assertEquals(knight, targets(with(PieceType.KNIGHT, from), from).size());
    }

    // Loop testing del bucle anidado: el interior da el máximo de vueltas (2).
    @Test
    void rookSlidesOnEmptyBoard() {
        assertEquals(Set.of("a2", "a3", "b1", "c1"), targets(with(PieceType.ROOK, A1), A1));
    }

    // Loop testing: el bucle interior da 0 vueltas (borde), 1 (pieza contigua) y 2 (libre).
    @Test
    void rookStopsAtFirstPiece() {
        Board board = with(PieceType.ROOK, A1).withPiece(new Position(1, 0), PieceType.KING);
        assertEquals(Set.of("a2", "b1", "c1"), targets(board, A1));
    }

    // Alfil: diagonal libre y diagonal bloqueada con captura.
    @Test
    void bishopSlidesDiagonally() {
        assertEquals(Set.of("b2", "c3"), targets(with(PieceType.BISHOP, A1), A1));
        Board blocked = with(PieceType.BISHOP, A1).withPiece(B2, PieceType.KING);
        assertEquals(Set.of("b2"), targets(blocked, A1));
    }

    // Dama: une los movimientos de torre y alfil.
    @Test
    void queenCombinesRookAndBishop() {
        assertEquals(Set.of("a2", "a3", "b1", "c1", "b2", "c3"),
                targets(with(PieceType.QUEEN, A1), A1));
    }

    // Partición válida; casilla de origen vacía como no válida.
    @Test
    void isLegalAcceptsPieceMove() {
        Board board = with(PieceType.ROOK, A1);
        assertTrue(MoveRules.isLegal(board, new Move(A1, new Position(2, 0))));
        assertFalse(MoveRules.isLegal(board, new Move(B2, A1)));
    }

    // Partición no válida: hay pieza pero no puede llegar; ni quedarse donde está.
    @Test
    void isLegalRejectsUnreachableTarget() {
        Board board = with(PieceType.ROOK, A1);
        assertFalse(MoveRules.isLegal(board, new Move(A1, B2)));
        assertFalse(MoveRules.isLegal(board, new Move(A1, A1)));
    }

    // Loop testing de legalMoves: 1 vuelta.
    @Test
    void legalMovesOfSinglePiece() {
        assertEquals(3, MoveRules.legalMoves(with(PieceType.KING, A1)).size());
    }

    // Loop testing: 0 vueltas (tablero vacío), 2 y n (5 piezas).
    @Test
    void legalMovesOfEveryPiece() {
        assertEquals(List.of(), MoveRules.legalMoves(Board.empty()));
        for (int pieces : new int[] {2, 5}) {
            Board board = Board.empty();
            for (int i = 0; i < pieces; i++) {
                board = board.withPiece(Position.fromIndex(i), PieceType.values()[i]);
            }
            Board current = board;
            long expected = current.pieces().keySet().stream()
                    .mapToLong(from -> MoveRules.legalMovesFrom(current, from).size())
                    .sum();
            assertEquals(expected, MoveRules.legalMoves(current).size());
        }
    }

    // Contrato: argumentos nulos y casilla fuera del tablero (frontera 3).
    @Test
    void rejectsInvalidArguments() {
        assertThrows(AssertionError.class, () -> MoveRules.legalMoves(null));
        assertThrows(AssertionError.class, () -> MoveRules.legalMovesFrom(null, A1));
        assertThrows(AssertionError.class, () -> MoveRules.legalMovesFrom(Board.empty(), null));
        assertThrows(AssertionError.class,
                () -> MoveRules.legalMovesFrom(Board.empty(), new Position(3, 0)));
        assertThrows(AssertionError.class, () -> MoveRules.isLegal(Board.empty(), null));
    }
}
