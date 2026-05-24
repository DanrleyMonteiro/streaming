package streaming.servicos;

import streaming.entidades.Genero;
import streaming.entidades.Midia;
import streaming.excecoes.MidiaNaoEncontradaException;

import java.util.List;

/**
 * Interface que define o contrato de qualquer serviço de streaming.
 * Garante que qualquer implementação futura siga as mesmas regras,
 * facilitando a troca de tecnologia (banco de dados, API remota, etc.).
 */
public interface IServicoStreaming {

    // --- CRUD de Mídias ---
    void adicionarMidia(Midia midia);
    void removerMidia(String id) throws MidiaNaoEncontradaException;
    Midia buscarMidiaPorId(String id) throws MidiaNaoEncontradaException;

    // --- Buscas ---
    List<Midia> buscarPorTitulo(String titulo);
    List<Midia> buscarPorArtista(String artista);
    List<Midia> buscarPorGenero(Genero genero);
    List<Midia> listarTodas();

    // --- Informações do catálogo ---
    int totalMidias();
    boolean contemMidia(String id);
}
