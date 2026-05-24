package streaming.servicos;

import streaming.entidades.Genero;
import streaming.entidades.Midia;
import streaming.excecoes.MidiaNaoEncontradaException;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Catálogo central do sistema. Implementa IServicoStreaming usando
 * um Map<String, Midia> para acesso O(1) por ID.
 */
public class Catalogo implements IServicoStreaming {

    // Map: ID → Midia  (acesso rápido por chave única)
    private final Map<String, Midia> midias;

    public Catalogo() {
        this.midias = new LinkedHashMap<>(); // mantém ordem de inserção
    }

    // ----------------------------------------------------------------
    // CRUD
    // ----------------------------------------------------------------

    @Override
    public void adicionarMidia(Midia midia) {
        Objects.requireNonNull(midia, "Mídia não pode ser nula");
        if (midias.containsKey(midia.getId())) {
            throw new IllegalArgumentException("Mídia já cadastrada: " + midia.getId());
        }
        midias.put(midia.getId(), midia);
        System.out.println("✔ Mídia adicionada: " + midia.getTitulo());
    }

    @Override
    public void removerMidia(String id) throws MidiaNaoEncontradaException {
        validarIdExistente(id);
        Midia removida = midias.remove(id);
        System.out.println("✔ Mídia removida: " + removida.getTitulo());
    }

    @Override
    public Midia buscarMidiaPorId(String id) throws MidiaNaoEncontradaException {
        validarIdExistente(id);
        return midias.get(id);
    }

    // ----------------------------------------------------------------
    // Buscas — retornam cópias imutáveis das listas
    // ----------------------------------------------------------------

    @Override
    public List<Midia> buscarPorTitulo(String titulo) {
        Objects.requireNonNull(titulo, "Título não pode ser nulo");
        String busca = titulo.trim().toLowerCase();
        return midias.values().stream()
                .filter(m -> m.getTitulo().toLowerCase().contains(busca))
                .collect(Collectors.toList());
    }

    @Override
    public List<Midia> buscarPorArtista(String artista) {
        Objects.requireNonNull(artista, "Artista não pode ser nulo");
        String busca = artista.trim().toLowerCase();
        return midias.values().stream()
                .filter(m -> m.getArtista().toLowerCase().contains(busca))
                .collect(Collectors.toList());
    }

    @Override
    public List<Midia> buscarPorGenero(Genero genero) {
        Objects.requireNonNull(genero, "Gênero não pode ser nulo");
        return midias.values().stream()
                .filter(m -> m.getGenero() == genero)
                .collect(Collectors.toList());
    }

    @Override
    public List<Midia> listarTodas() {
        return Collections.unmodifiableList(new ArrayList<>(midias.values()));
    }

    // ----------------------------------------------------------------
    // Informações
    // ----------------------------------------------------------------

    @Override
    public int totalMidias() {
        return midias.size();
    }

    @Override
    public boolean contemMidia(String id) {
        return midias.containsKey(id);
    }

    // ----------------------------------------------------------------
    // Interno
    // ----------------------------------------------------------------

    private void validarIdExistente(String id) throws MidiaNaoEncontradaException {
        if (id == null || id.isBlank()) {
            throw new MidiaNaoEncontradaException("ID inválido: não pode ser vazio.");
        }
        if (!midias.containsKey(id)) {
            throw new MidiaNaoEncontradaException(
                "Mídia com ID '" + id + "' não encontrada no catálogo.");
        }
    }
}
