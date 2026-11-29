package royalstudy.view;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

import royalstudy.model.Board;
import royalstudy.model.Challenge;
import royalstudy.model.Game;
import royalstudy.model.Move;
import royalstudy.model.PieceType;
import royalstudy.model.Position;

/** Vista de consola. Solo lee del modelo y escribe por pantalla; no contiene lógica de juego. */
public final class ConsoleView implements royalstudy.model.view.GameView {

    private final PrintStream out;
    private final Scanner in;

    public ConsoleView(InputStream input, PrintStream output) {
        this.in = new Scanner(input);
        this.out = output;
    }

    @Override
    public void showWelcome() {
        out.println("==============================");
        out.println("   THE ROYAL STUDY (solitario)");
        out.println("==============================");
    }

    @Override
    public void showHelp() {
        out.println();
        out.println("Cómo se juega:");
        out.println("  1. Mira el tablero y el objetivo.");
        out.println("  2. Estima el MÍNIMO de movimientos con:  est N");
        out.println("  3. Ejecuta tus movimientos, p. ej.:      a1 c2   (o a1-c2)");
        out.println("     Tienes como máximo N movimientos. "
                + "Todas las piezas pueden capturar a cualquiera.");
        out.println("  Punto si lo resuelves y tu estimación era exactamente el mínimo.");
        out.println();
        out.println("Comandos:");
        out.println("  est N            estimar movimientos");
        out.println("  a1 c2            mover la pieza de a1 a c2");
        out.println("  undo             deshacer el último movimiento");
        out.println("  reset            volver a la posición inicial (mantiene la estimación)");
        out.println("  hint             pista: siguiente movimiento de una solución óptima");
        out.println("  giveup           rendirse y ver la solución");
        out.println("  new [f|m|d]      nuevo reto (fácil / medio / difícil)");
        out.println("  help             esta ayuda");
        out.println("  quit             salir");
    }

    @Override
    public void render(Game game) {
        out.println();
        out.println("--- Puntos: " + game.getScore() + " | Rondas: " + game.getRounds() + " ---");
        out.println("Objetivo: " + game.getChallenge().goal().describe());
        out.println();
        printBoard(game.getCurrentBoard());
        out.println();
        switch (game.getPhase()) {
            case AWAITING_ESTIMATE ->
                    out.println("¿Cuántos movimientos como mínimo? Escribe: est N");
            case PLAYING -> out.println("Movimientos: " + game.getMovesPlayed().size()
                    + "/" + game.getEstimate()
                    + " (te quedan " + game.getMovesLeft() + ")");
            case FINISHED -> out.println("Ronda terminada. Escribe 'new' para otro reto.");
        }
    }

    @Override
    public void showOutcome(Game game) {
        Challenge challenge = game.getChallenge();
        out.println();
        switch (game.getLastOutcome()) {
            case PERFECT -> out.println("¡Perfecto! Lo resolviste con tu estimación exacta ("
                    + game.getEstimate()
                    + "). +1 punto.");
            case SOLVED_NOT_OPTIMAL -> out.println("Resuelto, pero se podía en "
                    + challenge.optimalMoves()
                    + " movimientos y estimaste "
                    + game.getEstimate() + ". Sin punto.");
            case FAILED -> out.println("No lo conseguiste esta vez.");
        }
        if (game.getLastOutcome() != Game.Outcome.PERFECT) {
            out.println("Solución óptima: " + formatMoves(challenge.optimalSolution()));
        }
        out.println("Puntos: " + game.getScore() + " en " + game.getRounds()
                + " rondas. Escribe 'new' para continuar.");
    }

    @Override
    public void showMessage(String message) {
        out.println(message);
    }

    @Override
    public void showError(String message) {
        out.println("! " + message);
    }

    @Override
    public void showGoodbye() {
        out.println("¡Hasta la próxima!");
    }

    @Override
    public String readInput(String prompt) {
        out.print(prompt);
        out.flush();
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    // ---------- Auxiliares de dibujo ----------

    private void printBoard(Board board) {
        out.println("    a b c");
        for (int row = Position.SIZE - 1; row >= 0; row--) {
            StringBuilder line = new StringBuilder("  " + (row + 1) + " ");
            for (int col = 0; col < Position.SIZE; col++) {
                PieceType piece = board.pieceAt(new Position(row, col));
                line.append(piece == null ? '.' : piece.symbol()).append(' ');
            }
            line.append(row + 1);
            out.println(line);
        }
        out.println("    a b c");
    }

    private String formatMoves(List<Move> moves) {
        return moves.stream().map(Move::toString).collect(Collectors.joining(", "));
    }
}
