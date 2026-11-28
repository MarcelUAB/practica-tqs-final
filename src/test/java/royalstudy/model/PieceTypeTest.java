package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Tests de PieceType. */
class PieceTypeTest {
    // Caja negra: símbolo de dos piezas concretas.
    @Test
    void kingAndQueenHaveTheirSymbol() {
        assertEquals('K', PieceType.KING.symbol());
        assertEquals('Q', PieceType.QUEEN.symbol());
    }

    // Partición: resto de piezas válidas (el caballo usa N, no K).
    @Test
    void rookBishopAndKnightHaveTheirSymbol() {
        assertEquals('R', PieceType.ROOK.symbol());
        assertEquals('B', PieceType.BISHOP.symbol());
        assertEquals('N', PieceType.KNIGHT.symbol());
    }

    // Caja negra: nombre visible de cada pieza.
    @Test
    void everyPieceHasItsDisplayName() {
        assertEquals("Rey", PieceType.KING.displayName());
        assertEquals("Dama", PieceType.QUEEN.displayName());
        assertEquals("Torre", PieceType.ROOK.displayName());
        assertEquals("Alfil", PieceType.BISHOP.displayName());
        assertEquals("Caballo", PieceType.KNIGHT.displayName());
    }

    // Valor límite: el juego tiene exactamente cinco tipos de pieza.
    @Test
    void thereAreExactlyFivePieceTypes() {
        assertEquals(5, PieceType.values().length);
    }
}
