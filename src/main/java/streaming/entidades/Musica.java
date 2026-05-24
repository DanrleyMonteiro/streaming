package streaming.entidades;

import streaming.excecoes.DuracaoInvalidaException;

public class Musica extends Midia {

    private String album;
    private int anoLancamento;
    private int numeraFaixa;

    public Musica(String titulo, String artista, int duracaoSegundos, Genero genero,
                  String album, int anoLancamento, int numeraFaixa)
            throws DuracaoInvalidaException {
        super(titulo, artista, duracaoSegundos, genero);
        this.album = (album != null) ? album.trim() : "Single";
        this.anoLancamento = anoLancamento;
        this.numeraFaixa = numeraFaixa;
    }

    // Construtor simplificado
    public Musica(String titulo, String artista, int duracaoSegundos, Genero genero)
            throws DuracaoInvalidaException {
        this(titulo, artista, duracaoSegundos, genero, "Single", 0, 0);
    }

    // --- Getters e Setters ---
    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public int getAnoLancamento() { return anoLancamento; }
    public void setAnoLancamento(int anoLancamento) { this.anoLancamento = anoLancamento; }

    public int getNumeraFaixa() { return numeraFaixa; }
    public void setNumeraFaixa(int numeraFaixa) { this.numeraFaixa = numeraFaixa; }

    @Override
    public String getTipoMidia() {
        return "MÚSICA";
    }

    @Override
    public String detalhes() {
        return String.format(
            "=== MÚSICA ===\n" +
            "  Título      : %s\n" +
            "  Artista     : %s\n" +
            "  Álbum       : %s\n" +
            "  Faixa Nº    : %d\n" +
            "  Ano         : %d\n" +
            "  Duração     : %s\n" +
            "  Gênero      : %s\n" +
            "  ID          : %s",
            getTitulo(), getArtista(), album, numeraFaixa,
            anoLancamento, getDuracaoFormatada(), getGenero(), getId()
        );
    }
}
