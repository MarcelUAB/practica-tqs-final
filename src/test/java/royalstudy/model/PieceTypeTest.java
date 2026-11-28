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
}
