package royalstudy.model;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

//Tests de la casilla del tablero
class PositionTest {

    // tests de isInside v1: casillas dentro del tablero

    // Caja negra, partición equivalente: casilla del centro, dentro del tablero
    @Test
    void isInsideCentralSquareIsInside(){
        assertTrue(new Position(1,1).isInside());
    }

    // Caja negra, valores límite: esquinas (0,0) y (2,2), extremos válidos.
    @Test
    void isInsideCornersAreInside() {
        assertTrue(new Position(0, 0).isInside());
        assertTrue(new Position(2, 2).isInside());
    }

    // tests de isInside v2: casillas fuera del tablero

    // Caja negra, partición equivalente: fila por debajo del rango.
    @Test
    void isInsideRowBelowRangeIsOutside() {
        assertFalse(new Position(-1, 1).isInside());
    }

    //Caja negra, partición equivalente: fila por encima del rango.
    @Test
    void isInsideRowAboveRangeIsOutside() {
        assertFalse(new Position(3, 1).isInside());
    }

    //Caja negra, partición equivalente: columna por debajo del rango. */
    @Test
    void isInsideColBelowRangeIsOutside() {
        assertFalse(new Position(1, -1).isInside());
    }

    //Caja negra, partición equivalente: columna por encima del rango. */
    @Test
    void isInsideColAboveRangeIsOutside() {
        assertFalse(new Position(1, 3).isInside());
    }

    //Caja negra, valores frontera: primer valor fuera en cada extremo. */
    @Test
    void isInsideFirstValuesOutsideBoundary() {
        assertFalse(new Position(-1, 0).isInside());
        assertFalse(new Position(0, -1).isInside());
        assertFalse(new Position(3, 2).isInside());
        assertFalse(new Position(2, 3).isInside());
    }

    //offset (v1: solo desplazamientos de fila)

    /** Caja negra, partición equivalente: desplazamiento positivo de fila. */
    @Test
    void offsetPositiveRowDeltaMovesRow() {
        assertEquals(new Position(2, 1), new Position(1, 1).offset(1, 0));
    }

    /** Caja negra, partición equivalente: desplazamiento negativo de fila. */
    @Test
    void offsetNegativeRowDeltaMovesRow() {
        assertEquals(new Position(0, 1), new Position(1, 1).offset(-1, 0));
    }


    // ---------- offset (versión 2: columna, nulo y fuera del tablero) ----------

    /** Caja negra, partición equivalente: desplazamiento de columna (+1 y -1). */
    @Test
    void offsetColumnDeltaMovesColumn() {
        assertEquals(new Position(1, 2), new Position(1, 1).offset(0, 1));
        assertEquals(new Position(1, 0), new Position(1, 1).offset(0, -1));
    }

    /** Caja negra, partición equivalente: desplazamiento nulo. */
    @Test
    void offsetZeroDeltaReturnsSameSquare() {
        assertEquals(new Position(1, 1), new Position(1, 1).offset(0, 0));
    }

    /** Caja negra, valor frontera: el resultado fuera del tablero no se recorta. */
    @Test
    void offsetResultOutsideBoardIsNotClamped() {
        Position outside = new Position(2, 2).offset(1, 1);
        assertEquals(new Position(3, 3), outside);
        assertFalse(outside.isInside());
    }

    // ---------- index (versión 1: primera fila) ----------

    /** Caja negra, partición equivalente + valor límite: primera fila, índice = columna. */
    @Test
    void indexFirstRowEqualsColumn() {
        assertEquals(0, new Position(0, 0).index());
        assertEquals(2, new Position(0, 2).index());
    }

    // ---------- index (versión 2: resto de filas) ----------

    /** Caja negra, partición equivalente: filas 1 y 2 suman un desplazamiento por fila. */
    @Test
    void indexLaterRowsAddRowOffset() {
        assertEquals(3, new Position(1, 0).index());
        assertEquals(4, new Position(1, 1).index());
    }

    /** Caja negra, valor límite: última casilla del tablero. */
    @Test
    void indexLastSquareIsEight() {
        assertEquals(8, new Position(2, 2).index());
    }

    // ---------- fromIndex (versión 1: primera fila) ----------

    /** Caja negra, partición equivalente + valor límite: primera fila. */
    @Test
    void fromIndexFirstRowEqualsColumn() {
        assertEquals(new Position(0, 0), Position.fromIndex(0));
        assertEquals(new Position(0, 2), Position.fromIndex(2));
    }

    // ---------- fromIndex (versión 2: resto de filas) ----------

    /** Caja negra, partición equivalente: índices de las filas 1 y 2. */
    @Test
    void fromIndexLaterRowsWrap() {
        assertEquals(new Position(1, 0), Position.fromIndex(3));
        assertEquals(new Position(1, 1), Position.fromIndex(4));
    }

    /** Caja negra, valor límite: último índice válido. */
    @Test
    void fromIndexLastIndexIsLastSquare() {
        assertEquals(new Position(2, 2), Position.fromIndex(8));
    }

    /** Consistencia: fromIndex es la inversa de index en las 9 casillas. */
    @Test
    void fromIndexIsInverseOfIndex() {
        for (int i = 0; i < Position.SIZE * Position.SIZE; i++) {
            assertEquals(i, Position.fromIndex(i).index());
        }
    }

    // ---------- fromIndex (versión 3: programación por contrato) ----------

    /** Contrato, precondición, valor frontera: índice -1 (primer valor inválido por abajo). */
    @Test
    void fromIndexNegativeViolatesPrecondition() {
        assertThrows(AssertionError.class, () -> Position.fromIndex(-1));
    }

    /** Contrato, precondición, valor frontera: índice 9 (primer valor inválido por arriba). */
    @Test
    void fromIndexNineViolatesPrecondition() {
        assertThrows(AssertionError.class, () -> Position.fromIndex(9));
    }

    // ---------- parse (versión 1: texto válido en minúscula) ----------

    /** Caja negra, partición equivalente + límites: casillas válidas a1 y c3. */
    @Test
    void parseValidLowercaseText() {
        assertEquals(Optional.of(new Position(0, 0)), Position.parse("a1"));
        assertEquals(Optional.of(new Position(2, 2)), Position.parse("c3"));
    }

    // ---------- parse (versión 2: entradas inválidas) ----------

    /**
     * Caja negra: null y vacío (partición), longitud errónea "a" y "a11" (frontera),
     * fuera de rango "d1", "a4", "a0" (primer valor fuera), formato incorrecto "11", "aa".
     */
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"a", "a11", "d1", "a4", "a0", "11", "aa"})
    void parseInvalidTextReturnsEmpty(String text) {
        assertTrue(Position.parse(text).isEmpty());
    }

    // ---------- parse (versión 3: mayúsculas) ----------

    /** Caja negra, partición equivalente: la columna en mayúscula también es válida. */
    @Test
    void parseUppercaseColumnIsAccepted() {
        assertEquals(Optional.of(new Position(1, 1)), Position.parse("B2"));
    }

    // ---------- toString ----------

    /** Caja negra, partición equivalente: letra de columna y número de fila. */
    @Test
    void toStringShowsColumnLetterAndRowNumber() {
        assertEquals("a1", new Position(0, 0).toString());
        assertEquals("c2", new Position(1, 2).toString());
    }
}
