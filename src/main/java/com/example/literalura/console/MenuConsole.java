package com.example.literalura.console;

import com.example.literalura.model.Autor;
import com.example.literalura.model.Livro;
import com.example.literalura.service.AutorService;
import com.example.literalura.service.LivroService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

@Component
public class MenuConsole implements CommandLineRunner {

    private final LivroService servicoLivro;
    private final AutorService servicoAutor;

    public MenuConsole(LivroService servicoLivro, AutorService servicoAutor) {
        this.servicoLivro = servicoLivro;
        this.servicoAutor = servicoAutor;
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        int opcao = -1;

        while (opcao != 0) {
            System.out.println("""
                ===== LiterAlura =====
                1) Buscar livro pelo título (via Gutendex e salvar no banco)
                2) Listar livros registrados
                3) Listar nossos autores
                4) Listar autores em determinado ano
                5) Listar livros em determinado idioma
                0) Sair
                """);
            System.out.print("Escolha: ");
            try {
                opcao = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                opcao = -1;
            }

            switch (opcao) {
                case 1 -> {
                    System.out.print("--Informe o título: ");
                    String titulo = sc.nextLine();
                    var livro = servicoLivro.adicionarLivroNoBanco(titulo);
                    if (livro != null) {
                        System.out.printf("""
                                - Id: %d
                                - Título: %s
                                - Autor: %s
                                - Idioma: %s
                                - Quantidade de downloads: %d
                                ------------------------------------------------------
                                """, livro.getId(), livro.getTitulo(),
                                livro.getAutor() != null ? livro.getAutor().getNome() : "Desconhecido",
                                livro.getIdioma(), livro.getDownloads());
                    }
                }
                case 2 -> {
                    List<Livro> livros = servicoLivro.obterLivrosRegistrados();
                    livros.forEach(l -> System.out.printf("""
                            - Id: %d
                            - Título: %s
                            - Autor: %s
                            - Idioma: %s
                            - Quantidade de downloads: %d
                            ------------------------------------------------------
                            """, l.getId(), l.getTitulo(),
                            l.getAutor() != null ? l.getAutor().getNome() : "Desconhecido",
                            l.getIdioma(), l.getDownloads()));
                }
                case 3 -> {
                    List<Autor> autores = servicoAutor.obterTodosAutores();
                    autores.forEach(a -> {
                        System.out.printf("""
                                - Id: %d
                                - Nome: %s
                                - Ano de nascimento: %d
                                - Ano de falecimento: %d
                                - Livros:
                                """, a.getId(), a.getNome(), a.getAnoNascimento(), a.getAnoFalecimento());
                        if (a.getLivros() == null || a.getLivros().isEmpty()) {
                            System.out.println("   Nenhum livro registrado.");
                        } else {
                            a.getLivros().forEach(l -> System.out.printf("   * %s (Idioma: %s | Downloads: %d)%n",
                                    l.getTitulo(), l.getIdioma(), l.getDownloads()));
                        }
                        System.out.println("------------------------------------------------------");
                    });
                }
                case 4 -> {
                    System.out.print("--Insira o ano: ");
                    int ano = Integer.parseInt(sc.nextLine());
                    List<Autor> autores = servicoAutor.obterAutoresVivosNoAno(ano);
                    autores.forEach(a -> System.out.println("Autor: " + a.getNome()
                            + " (Nasceu em: " + a.getAnoNascimento()
                            + " - Faleceu em: " + a.getAnoFalecimento() + ")"));
                }
                case 5 -> {
                    System.out.print("--Insira o idioma (pt, es, fr, en): ");
                    String idioma = sc.nextLine();
                    List<Livro> livros = servicoLivro.obterLivrosPorIdioma(idioma);
                    if (livros.isEmpty()) {
                        System.out.println("--Sem registros para o idioma: " + idioma.toUpperCase());
                    } else {
                        livros.forEach(l -> System.out.println("Livro: " + l.getTitulo()
                                + " - Autor: " + (l.getAutor() != null ? l.getAutor().getNome() : "Desconhecido")));
                    }
                }
                case 0 -> System.out.println("Encerrando. Até mais!");
                default -> System.out.println("Opção inválida.");
            }
        }
    }
}
