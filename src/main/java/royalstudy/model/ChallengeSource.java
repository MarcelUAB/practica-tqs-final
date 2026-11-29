package royalstudy.model;

/** Fuente de retos para una partida (el generador real o un stub en los tests). */
public interface ChallengeSource {

    Challenge generate(Difficulty difficulty);
}