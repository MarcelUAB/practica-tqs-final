package royalstudy.model;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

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
}
