package royalstudy.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests de Difficulty. */
class DifficultyTest {
    // accepts: valor límite superior de EASY (2 dentro, 3 fuera).
    @Test
    void easyUpperBoundary() {
        assertTrue(Difficulty.EASY.accepts(2));
        assertFalse(Difficulty.EASY.accepts(3));
    }
}
