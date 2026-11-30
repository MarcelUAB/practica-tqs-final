package royalstudy.model;

import java.util.Random;

/** Genera retos aleatorios resolubles y adecuados a la dificultad pedida. */
public final class ChallengeGenerator implements ChallengeSource {

    public ChallengeGenerator(Random random, Solver solver) {
    }

    @Override
    public Challenge generate(Difficulty difficulty) {
        throw new UnsupportedOperationException("pendiente");
    }
}
