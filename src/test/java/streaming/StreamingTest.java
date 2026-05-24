package streaming;

import org.junit.jupiter.api.*;
import streaming.entidades.*;
import streaming.excecoes.*;
import streaming.servicos.Catalogo;
import streaming.servicos.Playlist;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Testes do Sistema de Streaming")
class StreamingTest {

    private Catalogo catalogo;

    @BeforeEach
    void setUp() {
        catalogo = new Catalogo();
    }

    // ================================================================
    // 1. TESTES DE CADASTRO
    // ================================================================

    @Nested
    @DisplayName("1. Cadastro de Mídias")
    class CadastroTest {

        @Test
        @DisplayName("Deve aumentar o tamanho do catálogo ao adicionar uma música")
        void adicionarMusica_aumentaTamanho() throws DuracaoInvalidaException {
            assertEquals(0, catalogo.totalMidias(), "Catálogo deve estar vazio inicialmente");

            Musica m = new Musica("Bohemian Rhapsody", "Queen", 354, Genero.ROCK);
            catalogo.adicionarMidia(m);

            assertEquals(1, catalogo.totalMidias(), "Catálogo deve ter 1 mídia");
        }

        @Test
        @DisplayName("Deve adicionar múltiplas mídias corretamente")
        void adicionarMultiplasMidias_tamanhoCorreto() throws DuracaoInvalidaException {
            catalogo.adicionarMidia(new Musica("Música 1", "Artista A", 180, Genero.POP));
            catalogo.adicionarMidia(new Podcast("Ep. 1", "Programa X", 3600, 1));
            catalogo.adicionarMidia(new Audiobook("Livro Z", "Autor B", 7200, "Narrador N"));

            assertEquals(3, catalogo.totalMidias());
        }

        @Test
        @DisplayName("Deve registrar a mídia com os atributos corretos")
        void adicionarMusica_atributosCorretos() throws DuracaoInvalidaException {
            Musica m = new Musica("We Will Rock You", "Queen", 122, Genero.ROCK,
                                  "News of the World", 1977, 1);
            catalogo.adicionarMidia(m);

            assertTrue(catalogo.contemMidia(m.getId()));
            assertEquals("We Will Rock You", m.getTitulo());
            assertEquals("Queen", m.getArtista());
            assertEquals(122, m.getDuracaoSegundos());
            assertEquals(Genero.ROCK, m.getGenero());
            assertEquals("News of the World", m.getAlbum());
        }

        @Test
        @DisplayName("Não deve adicionar a mesma mídia duas vezes")
        void adicionarMidiaRepetida_lancaExcecao() throws DuracaoInvalidaException {
            Musica m = new Musica("Única", "Artista", 200, Genero.POP);
            catalogo.adicionarMidia(m);

            assertThrows(IllegalArgumentException.class, () -> catalogo.adicionarMidia(m));
        }
    }

    // ================================================================
    // 2. TESTES DE BUSCA
    // ================================================================

    @Nested
    @DisplayName("2. Busca no Catálogo")
    class BuscaTest {

        @BeforeEach
        void popular() throws DuracaoInvalidaException {
            catalogo.adicionarMidia(new Musica("Bohemian Rhapsody", "Queen", 354, Genero.ROCK));
            catalogo.adicionarMidia(new Musica("We Will Rock You", "Queen", 122, Genero.ROCK));
            catalogo.adicionarMidia(new Musica("We Are the Champions", "Queen", 180, Genero.ROCK));
            catalogo.adicionarMidia(new Musica("Shape of You", "Ed Sheeran", 234, Genero.POP));
        }

        @Test
        @DisplayName("Busca por 'Queen' deve retornar todas as músicas do Queen")
        void buscarPorArtista_Queen_retornaTres() {
            List<Midia> resultado = catalogo.buscarPorArtista("Queen");
            assertEquals(3, resultado.size(), "Devem existir 3 mídias do Queen");
        }

        @Test
        @DisplayName("Busca por artista deve ser case-insensitive")
        void buscarPorArtista_caseInsensitive() {
            List<Midia> minusculo = catalogo.buscarPorArtista("queen");
            List<Midia> maiusculo = catalogo.buscarPorArtista("QUEEN");
            assertEquals(minusculo.size(), maiusculo.size());
        }

        @Test
        @DisplayName("Busca por título parcial deve funcionar")
        void buscarPorTitulo_parcial() {
            List<Midia> resultado = catalogo.buscarPorTitulo("We");
            assertEquals(2, resultado.size(), "Deve encontrar 'We Will Rock You' e 'We Are the Champions'");
        }

        @Test
        @DisplayName("Busca por gênero ROCK deve retornar apenas as músicas de Rock")
        void buscarPorGenero_Rock() {
            List<Midia> resultado = catalogo.buscarPorGenero(Genero.ROCK);
            assertEquals(3, resultado.size());
            resultado.forEach(m -> assertEquals(Genero.ROCK, m.getGenero()));
        }

        @Test
        @DisplayName("Busca sem resultado deve retornar lista vazia")
        void buscarPorArtista_inexistente_listaVazia() {
            List<Midia> resultado = catalogo.buscarPorArtista("Artista Inexistente XYZ");
            assertTrue(resultado.isEmpty());
        }

        @Test
        @DisplayName("Busca por ID existente deve retornar a mídia correta")
        void buscarPorId_existente() throws DuracaoInvalidaException, MidiaNaoEncontradaException {
            Musica m = new Musica("Teste", "Artista", 200, Genero.POP);
            catalogo.adicionarMidia(m);

            Midia encontrada = catalogo.buscarMidiaPorId(m.getId());
            assertEquals(m.getId(), encontrada.getId());
            assertEquals("Teste", encontrada.getTitulo());
        }
    }

    // ================================================================
    // 3. TESTES DE EXCEÇÕES
    // ================================================================

    @Nested
    @DisplayName("3. Tratamento de Exceções")
    class ExcecoesTest {

        @Test
        @DisplayName("Duração zero deve lançar DuracaoInvalidaException")
        void duracaoZero_lancaExcecao() {
            assertThrows(DuracaoInvalidaException.class, () ->
                new Musica("Música Inválida", "Artista", 0, Genero.POP));
        }

        @Test
        @DisplayName("Duração negativa deve lançar DuracaoInvalidaException")
        void duracaoNegativa_lancaExcecao() {
            assertThrows(DuracaoInvalidaException.class, () ->
                new Musica("Música Inválida", "Artista", -30, Genero.POP));
        }

        @Test
        @DisplayName("Buscar ID inexistente no catálogo deve lançar MidiaNaoEncontradaException")
        void buscarIdInexistente_lancaExcecao() {
            assertThrows(MidiaNaoEncontradaException.class, () ->
                catalogo.buscarMidiaPorId("id-que-nao-existe"));
        }

        @Test
        @DisplayName("Remover ID inexistente deve lançar MidiaNaoEncontradaException")
        void removerIdInexistente_lancaExcecao() {
            assertThrows(MidiaNaoEncontradaException.class, () ->
                catalogo.removerMidia("id-inexistente"));
        }

        @Test
        @DisplayName("Buscar com ID vazio deve lançar MidiaNaoEncontradaException")
        void buscarIdVazio_lancaExcecao() {
            assertThrows(MidiaNaoEncontradaException.class, () ->
                catalogo.buscarMidiaPorId(""));
        }

        @Test
        @DisplayName("Adicionar mídia nula deve lançar NullPointerException")
        void adicionarMidiaNula_lancaExcecao() {
            assertThrows(NullPointerException.class, () ->
                catalogo.adicionarMidia(null));
        }

        @Test
        @DisplayName("Mensagem da DuracaoInvalidaException deve ser informativa")
        void duracaoInvalida_mensagemCorreta() {
            DuracaoInvalidaException ex = assertThrows(DuracaoInvalidaException.class, () ->
                new Musica("X", "Y", -5, Genero.POP));
            assertTrue(ex.getMessage().contains("-5"), "Mensagem deve conter a duração inválida");
        }
    }

    // ================================================================
    // 4. TESTES DE PLAYLIST (cálculo de duração)
    // ================================================================

    @Nested
    @DisplayName("4. Playlist — Cálculo de Duração")
    class PlaylistTest {

        @Test
        @DisplayName("Duração total: 3min + 2min = 5min (300s)")
        void calcularDuracao_3min_mais_2min() throws DuracaoInvalidaException {
            Playlist pl = new Playlist("Minha Playlist", "Usuário");

            pl.adicionarMidia(new Musica("Música A", "Artista", 180, Genero.POP)); // 3 min
            pl.adicionarMidia(new Musica("Música B", "Artista", 120, Genero.POP)); // 2 min

            assertEquals(300, pl.calcularDuracaoTotalSegundos(),
                "3min + 2min deve somar 300 segundos");
        }

        @Test
        @DisplayName("Duração formatada deve ser '05:00' para 300 segundos")
        void calcularDuracaoFormatada_5min() throws DuracaoInvalidaException {
            Playlist pl = new Playlist("Teste", "User");
            pl.adicionarMidia(new Musica("A", "X", 180, Genero.POP));
            pl.adicionarMidia(new Musica("B", "X", 120, Genero.POP));

            assertEquals("05:00", pl.calcularDuracaoTotalFormatada());
        }

        @Test
        @DisplayName("Playlist vazia deve ter duração zero")
        void playlistVazia_duracaoZero() {
            Playlist pl = new Playlist("Vazia", "User");
            assertEquals(0, pl.calcularDuracaoTotalSegundos());
        }

        @Test
        @DisplayName("Soma de várias mídias deve ser correta")
        void calcularDuracao_variasMedias() throws DuracaoInvalidaException {
            Playlist pl = new Playlist("Grande", "User");
            pl.adicionarMidia(new Musica("A", "X", 200, Genero.ROCK));
            pl.adicionarMidia(new Musica("B", "X", 150, Genero.ROCK));
            pl.adicionarMidia(new Podcast("Pod", "Host", 600, 1));
            pl.adicionarMidia(new Audiobook("Book", "Autor", 1000, "Narr"));

            int esperado = 200 + 150 + 600 + 1000;
            assertEquals(esperado, pl.calcularDuracaoTotalSegundos());
        }

        @Test
        @DisplayName("Não deve adicionar a mesma mídia duas vezes na playlist")
        void playlist_naoAdicionaDuplicata() throws DuracaoInvalidaException {
            Playlist pl = new Playlist("Sem Duplicatas", "User");
            Musica m = new Musica("Única", "X", 200, Genero.POP);

            pl.adicionarMidia(m);
            pl.adicionarMidia(m); // segunda inserção: ignorada

            assertEquals(1, pl.totalMidias());
        }

        @Test
        @DisplayName("Remover mídia inexistente da playlist deve lançar exceção")
        void removerMidiaInexistente_lancaExcecao() {
            Playlist pl = new Playlist("Teste", "User");
            assertThrows(MidiaNaoEncontradaException.class, () ->
                pl.removerMidia("id-que-nao-esta-aqui"));
        }

        @Test
        @DisplayName("Após remoção, duração total deve ser recalculada")
        void removerMidia_duracaoAtualizada() throws DuracaoInvalidaException, MidiaNaoEncontradaException {
            Playlist pl = new Playlist("Teste", "User");
            Musica a = new Musica("A", "X", 180, Genero.POP);
            Musica b = new Musica("B", "X", 120, Genero.POP);

            pl.adicionarMidia(a);
            pl.adicionarMidia(b);
            assertEquals(300, pl.calcularDuracaoTotalSegundos());

            pl.removerMidia(a.getId());
            assertEquals(120, pl.calcularDuracaoTotalSegundos());
        }
    }

    // ================================================================
    // 5. TESTES DE POLIMORFISMO
    // ================================================================

    @Nested
    @DisplayName("5. Polimorfismo — getTipoMidia e detalhes()")
    class PolimorfismoTest {

        @Test
        @DisplayName("Musica deve retornar tipo 'MÚSICA'")
        void musica_tipoCorreto() throws DuracaoInvalidaException {
            Midia m = new Musica("X", "Y", 100, Genero.POP);
            assertEquals("MÚSICA", m.getTipoMidia());
        }

        @Test
        @DisplayName("Podcast deve retornar tipo 'PODCAST'")
        void podcast_tipoCorreto() throws DuracaoInvalidaException {
            Midia p = new Podcast("X", "Y", 100, 1);
            assertEquals("PODCAST", p.getTipoMidia());
        }

        @Test
        @DisplayName("Audiobook deve retornar tipo 'AUDIOBOOK'")
        void audiobook_tipoCorreto() throws DuracaoInvalidaException {
            Midia a = new Audiobook("X", "Y", 100, "Narr");
            assertEquals("AUDIOBOOK", a.getTipoMidia());
        }

        @Test
        @DisplayName("detalhes() deve conter o título da mídia")
        void detalhes_contemTitulo() throws DuracaoInvalidaException {
            Midia m = new Musica("Bohemian Rhapsody", "Queen", 354, Genero.ROCK);
            assertTrue(m.detalhes().contains("Bohemian Rhapsody"));
        }
    }
}
