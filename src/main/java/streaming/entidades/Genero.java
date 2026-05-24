package streaming.entidades;

public enum Genero {
    ROCK,
    POP,
    MPB,
    JAZZ,
    CLASSICA,
    ELETRONICA,
    SERTANEJO,
    HIP_HOP,
    PODCAST,
    AUDIOBOOK,
    OUTRO;

    @Override
    public String toString() {
        return name().charAt(0) + name().substring(1).toLowerCase().replace("_", "-");
    }
}
