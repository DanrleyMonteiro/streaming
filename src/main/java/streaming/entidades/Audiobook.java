package streaming.entidades;

import streaming.excecoes.DuracaoInvalidaException;

public class Audiobook extends Midia {

    private String narrador;
    private String editora;
    private int totalCapitulos;

    public Audiobook(String titulo, String autor, int duracaoSegundos, Genero genero,
                     String narrador, String editora, int totalCapitulos)
            throws DuracaoInvalidaException {
        super(titulo, autor, duracaoSegundos, genero);
        this.narrador = (narrador != null) ? narrador.trim() : "Não informado";
        this.editora = (editora != null) ? editora.trim() : "Não informado";
        this.totalCapitulos = totalCapitulos;
    }

    // Construtor simplificado
    public Audiobook(String titulo, String autor, int duracaoSegundos, String narrador)
            throws DuracaoInvalidaException {
        this(titulo, autor, duracaoSegundos, Genero.AUDIOBOOK, narrador, "Não informado", 0);
    }

    // --- Getters e Setters ---
    public String getNarrador() { return narrador; }
    public void setNarrador(String narrador) { this.narrador = narrador; }

    public String getEditora() { return editora; }
    public void setEditora(String editora) { this.editora = editora; }

    public int getTotalCapitulos() { return totalCapitulos; }
    public void setTotalCapitulos(int totalCapitulos) { this.totalCapitulos = totalCapitulos; }

    @Override
    public String getTipoMidia() {
        return "AUDIOBOOK";
    }

    @Override
    public String detalhes() {
        return String.format(
            "=== AUDIOBOOK ===\n" +
            "  Título      : %s\n" +
            "  Autor       : %s\n" +
            "  Narrador    : %s\n" +
            "  Editora     : %s\n" +
            "  Capítulos   : %d\n" +
            "  Duração     : %s\n" +
            "  Gênero      : %s\n" +
            "  ID          : %s",
            getTitulo(), getArtista(), narrador, editora,
            totalCapitulos, getDuracaoFormatada(), getGenero(), getId()
        );
    }
}
