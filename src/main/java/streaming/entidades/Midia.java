package streaming.entidades;

import streaming.excecoes.DuracaoInvalidaException;

import java.util.Objects;
import java.util.UUID;

public abstract class Midia {

    private final String id;
    private String titulo;
    private String artista;
    private int duracaoSegundos; // duração em segundos
    private Genero genero;

    public Midia(String titulo, String artista, int duracaoSegundos, Genero genero)
            throws DuracaoInvalidaException {
        validarDuracao(duracaoSegundos);
        this.id = UUID.randomUUID().toString();
        this.titulo = Objects.requireNonNull(titulo, "Título não pode ser nulo").trim();
        this.artista = Objects.requireNonNull(artista, "Artista não pode ser nulo").trim();
        this.duracaoSegundos = duracaoSegundos;
        this.genero = Objects.requireNonNull(genero, "Gênero não pode ser nulo");
    }

    // --- Validação ---
    private void validarDuracao(int duracao) throws DuracaoInvalidaException {
        if (duracao <= 0) {
            throw new DuracaoInvalidaException(
                "Duração inválida: " + duracao + "s. A duração deve ser maior que zero."
            );
        }
    }

    // --- Getters ---
    public String getId() { return id; }

    public String getTitulo() { return titulo; }

    public String getArtista() { return artista; }

    public int getDuracaoSegundos() { return duracaoSegundos; }

    public Genero getGenero() { return genero; }

    // --- Setters com validação ---
    public void setTitulo(String titulo) {
        this.titulo = Objects.requireNonNull(titulo, "Título não pode ser nulo").trim();
    }

    public void setArtista(String artista) {
        this.artista = Objects.requireNonNull(artista, "Artista não pode ser nulo").trim();
    }

    public void setDuracaoSegundos(int duracaoSegundos) throws DuracaoInvalidaException {
        validarDuracao(duracaoSegundos);
        this.duracaoSegundos = duracaoSegundos;
    }

    public void setGenero(Genero genero) {
        this.genero = Objects.requireNonNull(genero, "Gênero não pode ser nulo");
    }

    // --- Utilitário ---
    public String getDuracaoFormatada() {
        int horas = duracaoSegundos / 3600;
        int minutos = (duracaoSegundos % 3600) / 60;
        int segundos = duracaoSegundos % 60;
        if (horas > 0) {
            return String.format("%02d:%02d:%02d", horas, minutos, segundos);
        }
        return String.format("%02d:%02d", minutos, segundos);
    }

    // --- Método abstrato — cada subclasse define seu tipo ---
    public abstract String getTipoMidia();

    // --- Polimorfismo: exibição detalhada varia por subclasse ---
    public abstract String detalhes();

    @Override
    public String toString() {
        return String.format("[%s] %s - %s | Duração: %s | Gênero: %s",
                getTipoMidia(), titulo, artista, getDuracaoFormatada(), genero);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Midia)) return false;
        Midia midia = (Midia) o;
        return id.equals(midia.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
