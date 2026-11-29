package royalstudy.model;

/** Movimiento de una pieza de una casilla a otra (puede ser una captura). */
public record Move(Position from, Position to) {
    @Override
    public String toString() {
        return from + "-" + to;
    }
}
