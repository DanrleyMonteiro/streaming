package streaming.servicos;

import streaming.entidades.Midia;
import streaming.excecoes.MidiaNaoEncontradaException;
import streaming.excecoes.PlaylistVaziaException;

import java.util.*;

/**
 * Playlist de um usuário. Usa List para permitir duplicatas e manter ordem.
 * Também mantém um Set de IDs para verificação rápida de duplicata.
 */
public class Playlist {

    private final String nome;
    private final String proprietario;
    private final List<Midia> midias;
    private final Set<String> idsAdicionados; // evita duplicata eficientemente

    public Playlist(String nome, String proprietario) {
        this.nome = Objects.requireNonNull(nome, "Nome não pode ser nulo").trim();
        this.proprietario = Objects.requireNonNull(proprietario, "Proprietário não pode ser nulo").trim();
        this.midias = new ArrayList<>();
        this.idsAdicionados = new LinkedHashSet<>();
    }

    // ----------------------------------------------------------------
    // Gerenciamento de mídias
    // ----------------------------------------------------------------

    public void adicionarMidia(Midia midia) {
        Objects.requireNonNull(midia, "Mídia não pode ser nula");
        if (idsAdicionados.contains(midia.getId())) {
            System.out.println("⚠ Mídia já está na playlist: " + midia.getTitulo());
            return;
        }
        midias.add(midia);
        idsAdicionados.add(midia.getId());
        System.out.println("✔ Adicionado à playlist '" + nome + "': " + midia.getTitulo());
    }

    public void removerMidia(String id) throws MidiaNaoEncontradaException {
        if (!idsAdicionados.contains(id)) {
            throw new MidiaNaoEncontradaException(
                "Mídia com ID '" + id + "' não encontrada na playlist '" + nome + "'.");
        }
        midias.removeIf(m -> m.getId().equals(id));
        idsAdicionados.remove(id);
        System.out.println("✔ Mídia removida da playlist '" + nome + "'.");
    }

    // ----------------------------------------------------------------
    // Cálculos
    // ----------------------------------------------------------------

    /**
     * Retorna a duração total da playlist em segundos.
     */
    public int calcularDuracaoTotalSegundos() {
        return midias.stream()
                .mapToInt(Midia::getDuracaoSegundos)
                .sum();
    }

    /**
     * Retorna a duração total formatada (HH:MM:SS ou MM:SS).
     */
    public String calcularDuracaoTotalFormatada() {
        int total = calcularDuracaoTotalSegundos();
        int horas = total / 3600;
        int minutos = (total % 3600) / 60;
        int segundos = total % 60;
        if (horas > 0) {
            return String.format("%02d:%02d:%02d", horas, minutos, segundos);
        }
        return String.format("%02d:%02d", minutos, segundos);
    }

    /**
     * Retorna a mídia mais longa da playlist.
     */
    public Midia midiaMaisLonga() throws PlaylistVaziaException {
        if (midias.isEmpty()) {
            throw new PlaylistVaziaException("A playlist '" + nome + "' está vazia.");
        }
        return midias.stream()
                .max(Comparator.comparingInt(Midia::getDuracaoSegundos))
                .orElseThrow();
    }

    // ----------------------------------------------------------------
    // Getters
    // ----------------------------------------------------------------

    public String getNome() { return nome; }
    public String getProprietario() { return proprietario; }
    public List<Midia> getMidias() { return Collections.unmodifiableList(midias); }
    public int totalMidias() { return midias.size(); }
    public boolean estaVazia() { return midias.isEmpty(); }

    // ----------------------------------------------------------------
    // Exibição
    // ----------------------------------------------------------------

    public void exibir() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.printf("║  Playlist: %-31s║%n", nome);
        System.out.printf("║  Dono    : %-31s║%n", proprietario);
        System.out.printf("║  Mídias  : %-31d║%n", midias.size());
        System.out.printf("║  Duração : %-31s║%n", calcularDuracaoTotalFormatada());
        System.out.println("╚══════════════════════════════════════════╝");

        if (midias.isEmpty()) {
            System.out.println("  (playlist vazia)");
        } else {
            for (int i = 0; i < midias.size(); i++) {
                System.out.printf("  %2d. %s%n", i + 1, midias.get(i));
            }
        }
    }
}
