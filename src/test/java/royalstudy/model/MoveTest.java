package royalstudy.model;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

/** Tests del movimiento. */
class MoveTest {

    /** Caja negra, partición equivalente: texto con formato "origen-destino". */
    @Test
    void toStringShowsFromDashTo() {
        assertEquals("a1-b2", new Move(new Position(0, 0), new Position(1, 1)).toString());
    }
}
