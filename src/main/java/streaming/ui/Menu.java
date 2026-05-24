package streaming.ui;

import streaming.entidades.*;
import streaming.excecoes.*;
import streaming.servicos.Catalogo;
import streaming.servicos.Playlist;

import java.util.*;

/**
 * Usa o Scanner para ler as entradas
 */
public class Menu {

    private final Scanner scanner;
    private final Catalogo catalogo;
    private final Map<String, Playlist> playlists; // nome → Playlist

    public Menu() {
        this.scanner = new Scanner(System.in);
        this.catalogo = new Catalogo();
        this.playlists = new LinkedHashMap<>();
        popularDadosIniciais();
    }

    // ----------------------------------------------------------------
    // Loop principal
    // ----------------------------------------------------------------

    public void iniciar() {
        System.out.println("\n|------------------------------------------|");
        System.out.println("|     * SISTEMA DE STREAMING *              |");
        System.out.println("|-------------------------------------------|");

        boolean rodando = true;
        while (rodando) {
            exibirMenuPrincipal();
            int opcao = lerInteiro("Escolha: ");

            switch (opcao) {
                case 1 -> menuCatalogo();
                case 2 -> menuPlaylist();
                case 3 -> menuBusca();
                case 0 -> {
                    System.out.println("\nAté logo! :>");
                    rodando = false;
                }
                default -> System.out.println(":< Opção inválida.");
            }
        }
        scanner.close();
    }

    // ----------------------------------------------------------------
    // Submenus
    // ----------------------------------------------------------------

    private void exibirMenuPrincipal() {
        System.out.println("\n--- MENU ---");
        System.out.println(" 1. Gerenciar Catálogo");
        System.out.println(" 2. Gerenciar Playlists");
        System.out.println(" 3. Buscar Mídias");
        System.out.println(" 0. Sair");
    }

    private void menuCatalogo() {
        System.out.println("\n--- CATÁLOGO (" + catalogo.totalMidias() + " mídias) ---");
        System.out.println(" 1. Adicionar Música");
        System.out.println(" 2. Adicionar Podcast");
        System.out.println(" 3. Adicionar Audiobook");
        System.out.println(" 4. Remover Mídia por ID");
        System.out.println(" 5. Listar Todas as Mídias");
        System.out.println(" 6. Buscar Detalhes por ID");
        System.out.println(" 0. Voltar");

        int opcao = lerInteiro("Escolha: ");
        switch (opcao) {
            case 1 -> adicionarMusica();
            case 2 -> adicionarPodcast();
            case 3 -> adicionarAudiobook();
            case 4 -> removerMidia();
            case 5 -> listarTodas();
            case 6 -> buscarPorId();
            case 0 -> {}
            default -> System.out.println(":< Opção inválida.");
        }
    }

    private void menuPlaylist() {
        System.out.println("\n--- PLAYLISTS ---");
        System.out.println(" 1. Criar nova Playlist");
        System.out.println(" 2. Adicionar Mídia a Playlist");
        System.out.println(" 3. Remover Mídia de Playlist");
        System.out.println(" 4. Exibir Playlist");
        System.out.println(" 5. Listar Playlists");
        System.out.println(" 0. Voltar");

        int opcao = lerInteiro("Escolha: ");
        switch (opcao) {
            case 1 -> criarPlaylist();
            case 2 -> adicionarMidiaPlaylist();
            case 3 -> removerMidiaPlaylist();
            case 4 -> exibirPlaylist();
            case 5 -> listarPlaylists();
            case 0 -> {}
            default -> System.out.println(":< Opção inválida.");
        }
    }

    private void menuBusca() {
        System.out.println("\n--- BUSCAR ---");
        System.out.println(" 1. Por Título");
        System.out.println(" 2. Por Artista/Autor/Host");
        System.out.println(" 3. Por Gênero");
        System.out.println(" 0. Voltar");

        int opcao = lerInteiro("Escolha: ");
        switch (opcao) {
            case 1 -> {
                String titulo = lerString("Título (parcial): ");
                exibirLista(catalogo.buscarPorTitulo(titulo));
            }
            case 2 -> {
                String artista = lerString("Artista/Autor: ");
                exibirLista(catalogo.buscarPorArtista(artista));
            }
            case 3 -> {
                System.out.println("Gêneros: " + Arrays.toString(Genero.values()));
                String gen = lerString("Gênero: ").toUpperCase().replace("-", "_");
                try {
                    exibirLista(catalogo.buscarPorGenero(Genero.valueOf(gen)));
                } catch (IllegalArgumentException e) {
                    System.out.println(":'< Gênero inválido.");
                }
            }
            case 0 -> {}
        }
    }

    // ----------------------------------------------------------------
    // Pra o catalogo!!!!
    // ----------------------------------------------------------------

    private void adicionarMusica() {
        try {
            System.out.println("\n-- Nova Música --");
            String titulo = lerString("Título: ");
            String artista = lerString("Artista: ");
            int duracao = lerInteiro("Duração (segundos): ");
            String album = lerString("Álbum: ");
            int ano = lerInteiro("Ano de lançamento: ");
            Genero genero = lerGenero();

            Musica m = new Musica(titulo, artista, duracao, genero, album, ano, 0);
            catalogo.adicionarMidia(m);

        } catch (DuracaoInvalidaException e) {
            System.out.println("X Erro: " + e.getMessage());
        }
    }

    private void adicionarPodcast() {
        try {
            System.out.println("\n-- Novo Podcast --");
            String titulo = lerString("Título do episódio: ");
            String programa = lerString("Nome do programa: ");
            String host = lerString("Host: ");
            int episodio = lerInteiro("Número do episódio: ");
            int duracao = lerInteiro("Duração (segundos): ");
            String descricao = lerString("Descrição: ");

            Podcast p = new Podcast(titulo, programa, duracao, Genero.PODCAST,
                                    host, episodio, descricao);
            catalogo.adicionarMidia(p);

        } catch (DuracaoInvalidaException e) {
            System.out.println("X Erro: " + e.getMessage());
        }
    }

    private void adicionarAudiobook() {
        try {
            System.out.println("\n-- Novo Audiobook --");
            String titulo = lerString("Título: ");
            String autor = lerString("Autor: ");
            String narrador = lerString("Narrador: ");
            String editora = lerString("Editora: ");
            int duracao = lerInteiro("Duração (segundos): ");

            Audiobook a = new Audiobook(titulo, autor, duracao, Genero.AUDIOBOOK,
                                        narrador, editora, 0);
            catalogo.adicionarMidia(a);

        } catch (DuracaoInvalidaException e) {
            System.out.println("X Erro: " + e.getMessage());
        }
    }

    private void removerMidia() {
        String id = lerString("ID da mídia: ");
        try {
            catalogo.removerMidia(id);
        } catch (MidiaNaoEncontradaException e) {
            System.out.println("X " + e.getMessage());
        }
    }

    private void listarTodas() {
        List<Midia> todas = catalogo.listarTodas();
        if (todas.isEmpty()) {
            System.out.println("Catálogo vazio.");
            return;
        }
        System.out.println("\n--- TODAS AS MÍDIAS (" + todas.size() + ") ---");
        todas.forEach(System.out::println);
    }

    private void buscarPorId() {
        String id = lerString("ID: ");
        try {
            System.out.println(catalogo.buscarMidiaPorId(id).detalhes());
        } catch (MidiaNaoEncontradaException e) {
            System.out.println("X " + e.getMessage());
        }
    }

    // ----------------------------------------------------------------
    // Ações de playlist
    // ----------------------------------------------------------------

    private void criarPlaylist() {
        String nome = lerString("Nome da playlist: ");
        String dono = lerString("Seu nome: ");
        if (playlists.containsKey(nome.toLowerCase())) {
            System.out.println("X Playlist '" + nome + "' já existe.");
            return;
        }
        playlists.put(nome.toLowerCase(), new Playlist(nome, dono));
        System.out.println("✔ Playlist '" + nome + "' criada!");
    }

    private void adicionarMidiaPlaylist() {
        Playlist pl = selecionarPlaylist();
        if (pl == null) return;
        String id = lerString("ID da mídia: ");
        try {
            Midia m = catalogo.buscarMidiaPorId(id);
            pl.adicionarMidia(m);
        } catch (MidiaNaoEncontradaException e) {
            System.out.println("X " + e.getMessage());
        }
    }

    private void removerMidiaPlaylist() {
        Playlist pl = selecionarPlaylist();
        if (pl == null) return;
        String id = lerString("ID da mídia: ");
        try {
            pl.removerMidia(id);
        } catch (MidiaNaoEncontradaException e) {
            System.out.println("X " + e.getMessage());
        }
    }

    private void exibirPlaylist() {
        Playlist pl = selecionarPlaylist();
        if (pl != null) pl.exibir();
    }

    private void listarPlaylists() {
        if (playlists.isEmpty()) {
            System.out.println("Nenhuma playlist criada.");
            return;
        }
        System.out.println("\n--- PLAYLISTS ---");
        playlists.values().forEach(p ->
            System.out.printf("  %-20s | %d mídias | %s%n",
                p.getNome(), p.totalMidias(), p.calcularDuracaoTotalFormatada()));
    }

    private Playlist selecionarPlaylist() {
        if (playlists.isEmpty()) {
            System.out.println("X Nenhuma playlist criada ainda.");
            return null;
        }
        listarPlaylists();
        String nome = lerString("Nome da playlist: ");
        Playlist pl = playlists.get(nome.toLowerCase());
        if (pl == null) {
            System.out.println("X Playlist não encontrada.");
        }
        return pl;
    }

    // ------------------------
    // Utilitários
    // ------------------------

    private void exibirLista(List<Midia> lista) {
        if (lista.isEmpty()) {
            System.out.println("Nenhum resultado encontrado.");
        } else {
            lista.forEach(System.out::println);
        }
    }

    private Genero lerGenero() {
        System.out.println("Gêneros disponíveis: " + Arrays.toString(Genero.values()));
        while (true) {
            try {
                String entrada = lerString("Gênero: ").toUpperCase().replace("-", "_");
                return Genero.valueOf(entrada);
            } catch (IllegalArgumentException e) {
                System.out.println("X - Gênero inválido. Tente novamente.");
            }
        }
    }

    private String lerString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int lerInteiro(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro válido.");
            }
        }
    }

    // ----------------------------------------------------------------
    // Dados para teste
    // ----------------------------------------------------------------

    private void popularDadosIniciais() {
        try {
            catalogo.adicionarMidia(new Musica("Bohemian Rhapsody", "Queen", 354, Genero.ROCK,
                    "A Night at the Opera", 1975, 11));
            catalogo.adicionarMidia(new Musica("We Will Rock You", "Queen", 122, Genero.ROCK,
                    "News of the World", 1977, 1));
            catalogo.adicionarMidia(new Musica("Shape of You", "Ed Sheeran", 234, Genero.POP,
                    "÷ (Divide)", 2017, 1));
            catalogo.adicionarMidia(new Musica("Águas de Março", "Elis Regina", 187, Genero.MPB,
                    "Elis", 1972, 3));
            catalogo.adicionarMidia(new Podcast("Tecnologia e Futuro #42",
                    "NerdCast", 3600, Genero.PODCAST, "Alexandre Ottoni", 42,
                    "Discussão sobre o mercado de trabalho."));
            catalogo.adicionarMidia(new Audiobook("O Pequeno Príncipe",
                    "Antoine de Saint-Exupéry", 7200, Genero.AUDIOBOOK,
                    "Eduardo Dusek", "Agir", 27));
            System.out.println("Dados iniciais carregados com sucesso!\n");
        } catch (DuracaoInvalidaException e) {
            System.out.println("Erro nos dados iniciais: " + e.getMessage());
        }
    }
}
