package royalstudy.model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Tests de Difficulty. */
class DifficultyTest {
    // accepts: valor límite superior de EASY (2 dentro, 3 fuera).
    @Test
    void easyUpperBoundary() {
        assertTrue(Difficulty.EASY.accepts(2));
        assertFalse(Difficulty.EASY.accepts(3));
    }

    // accepts: límite inferior de EASY (0 fuera, 1 dentro).
    @Test
    void easyLowerBoundary() {
        assertFalse(Difficulty.EASY.accepts(0));
        assertTrue(Difficulty.EASY.accepts(1));
    }

    // accepts: MEDIUM solo admite 3; límites 2, 3 y 4.
    @Test
    void mediumBoundaries() {
        assertFalse(Difficulty.MEDIUM.accepts(2));
        assertTrue(Difficulty.MEDIUM.accepts(3));
        assertFalse(Difficulty.MEDIUM.accepts(4));
    }

    // accepts: HARD empieza en 4 y no tiene máximo.
    @Test
    void hardBoundaries() {
        assertFalse(Difficulty.HARD.accepts(3));
        assertTrue(Difficulty.HARD.accepts(4));
        assertTrue(Difficulty.HARD.accepts(Integer.MAX_VALUE));
    }

    // label: método simple (getter), un valor por constante.
    @Test
    void labels() {
        assertEquals("Fácil", Difficulty.EASY.label());
        assertEquals("Medio", Difficulty.MEDIUM.label());
        assertEquals("Difícil", Difficulty.HARD.label());
    }

    // distance: particiones "por debajo del rango" y "dentro del rango".
    @Test
    void distanceBelowAndInsideRange() {
        assertEquals(2, Difficulty.MEDIUM.distance(1));
        assertEquals(1, Difficulty.MEDIUM.distance(2));
        assertEquals(0, Difficulty.MEDIUM.distance(3));
    }

    // distance: partición "por encima del rango" y límites de HARD.
    // Caja blanca: recorre las dos ramas del método.
    @Test
    void distanceAboveRange() {
        assertEquals(1, Difficulty.MEDIUM.distance(4));
        assertEquals(3, Difficulty.EASY.distance(5));
        assertEquals(1, Difficulty.HARD.distance(3));
        assertEquals(0, Difficulty.HARD.distance(Integer.MAX_VALUE));
    }

    // parse: una entrada válida por dificultad y una no válida.
    @Test
    void parseSpanishWords() {
        assertEquals(Optional.of(Difficulty.EASY), Difficulty.parse("facil"));
        assertEquals(Optional.of(Difficulty.MEDIUM), Difficulty.parse("medio"));
        assertEquals(Optional.of(Difficulty.HARD), Difficulty.parse("dificil"));
        assertEquals(Optional.empty(), Difficulty.parse("imposible"));
    }

    // parse: todos los alias (caja blanca: cada etiqueta del switch).
    @Test
    void parseAliases() {
        for (String text : new String[] {"easy", "fácil", "f", "e"}) {
            assertEquals(Optional.of(Difficulty.EASY), Difficulty.parse(text), text);
        }
        for (String text : new String[] {"medium", "m"}) {
            assertEquals(Optional.of(Difficulty.MEDIUM), Difficulty.parse(text), text);
        }
        for (String text : new String[] {"hard", "difícil", "d", "h"}) {
            assertEquals(Optional.of(Difficulty.HARD), Difficulty.parse(text), text);
        }
    }

    // parse: mayúsculas aceptadas; cadena vacía como caso límite.
    @Test
    void parseIgnoresCaseAndRejectsEmpty() {
        assertEquals(Optional.of(Difficulty.HARD), Difficulty.parse("HARD"));
        assertEquals(Optional.empty(), Difficulty.parse(""));
    }

    // parse: caso límite, entrada null.
    @Test
    void parseNullIsEmpty() {
        assertEquals(Optional.empty(), Difficulty.parse(null));
    }
}
