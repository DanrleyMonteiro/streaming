package streaming.entidades;

import streaming.excecoes.DuracaoInvalidaException;

public class Podcast extends Midia {

    private String host;
    private int numeroEpisodio;
    private String descricao;

    public Podcast(String titulo, String artista, int duracaoSegundos, Genero genero,
                   String host, int numeroEpisodio, String descricao)
            throws DuracaoInvalidaException {
        super(titulo, artista, duracaoSegundos, genero);
        this.host = (host != null) ? host.trim() : artista;
        this.numeroEpisodio = numeroEpisodio;
        this.descricao = (descricao != null) ? descricao.trim() : "";
    }

    // Construtor simplificado
    public Podcast(String titulo, String host, int duracaoSegundos, int numeroEpisodio)
            throws DuracaoInvalidaException {
        this(titulo, host, duracaoSegundos, Genero.PODCAST, host, numeroEpisodio, "");
    }

    // --- Getters e Setters ---
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }

    public int getNumeroEpisodio() { return numeroEpisodio; }
    public void setNumeroEpisodio(int numeroEpisodio) { this.numeroEpisodio = numeroEpisodio; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    @Override
    public String getTipoMidia() {
        return "PODCAST";
    }

    @Override
    public String detalhes() {
        return String.format(
            "=== PODCAST ===\n" +
            "  Título      : %s\n" +
            "  Programa    : %s\n" +
            "  Host        : %s\n" +
            "  Episódio Nº : %d\n" +
            "  Duração     : %s\n" +
            "  Descrição   : %s\n" +
            "  Gênero      : %s\n" +
            "  ID          : %s",
            getTitulo(), getArtista(), host, numeroEpisodio,
            getDuracaoFormatada(), descricao, getGenero(), getId()
        );
    }
}
