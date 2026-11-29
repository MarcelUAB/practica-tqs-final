package royalstudy.model;

import java.util.List;
import java.util.Optional;

/** Busca la solución más corta de un reto. */
public interface Solver {

    /** Lista de movimientos más corta, vacía si ya está resuelto, o vacío si no hay solución. */
    Optional<List<Move>> solve(Board start, Goal goal);
}