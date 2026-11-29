package royalstudy.model;

/** Doble de prueba hecho a mano: devuelve siempre el mismo reto y registra las llamadas. */
class StubChallengeSource implements ChallengeSource {

    private final Challenge challenge;
    private int calls;
    private Difficulty lastDifficulty;

    StubChallengeSource(Challenge challenge) {
        this.challenge = challenge;
    }

    @Override
    public Challenge generate(Difficulty difficulty) {
        calls++;
        lastDifficulty = difficulty;
        return challenge;
    }

    int calls() {
        return calls;
    }

    Difficulty lastDifficulty() {
        return lastDifficulty;
    }
}
