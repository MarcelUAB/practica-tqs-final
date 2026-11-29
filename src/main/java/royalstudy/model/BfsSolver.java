package royalstudy.model;


import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Deque;
import java.util.ArrayDeque;
import java.util.LinkedList;

/** Busca la solución más corta con una búsqueda en anchura (BFS). */
public final class BfsSolver implements Solver {
    private record Step(Board previous, Move move) {
    }

    @Override
    public Optional<List<Move>> solve(Board start, Goal goal) {
        assert start != null && goal != null : "tablero u objetivo nulo";
        if(goal.isSatisfied(start)) {
            return Optional.of(List.of());
        }
        Map<Board, Step> visited = new HashMap<>();
        visited.put(start, null);
        Deque<Board> queue = new ArrayDeque<>();
        queue.add(start);

        while (!queue.isEmpty()) {
            Board current = queue.poll();
            for (Move move : MoveRules.legalMoves(current)) {
                Board next = current.apply(move);
                if (visited.containsKey(next)) {
                    continue;
                }
                visited.put(next, new Step(current, move));
                if (goal.isSatisfied(next)) {
                    return Optional.of(rebuildPath(visited, next));
                }
                queue.add(next);
            }
        }
        return Optional.empty();
    }
    private List<Move> rebuildPath(Map<Board, Step> visited, Board end) {
        LinkedList<Move> path = new LinkedList<>();
        Board cursor = end;
        Step step;
        while ((step = visited.get(cursor)) != null) {
            path.addFirst(step.move());
            cursor = step.previous();
        }
        return path;
    }
}