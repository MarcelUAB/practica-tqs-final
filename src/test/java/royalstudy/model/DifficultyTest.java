package royalstudy.model;

import org.junit.jupiter.api.Test;

/** Tests de Difficulty. */
class DifficultyTest {
    // accepts: valor límite superior de EASY (2 dentro, 3 fuera).
    @Test
    void easyUpperBoundary() {
        assertTrue(Difficulty.EASY.accepts(2));
        assertFalse(Difficulty.EASY.accepts(3));
    }
}
