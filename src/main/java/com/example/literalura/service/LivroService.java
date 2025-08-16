package com.example.literalura.service;


import com.example.literalura.model.Autor;
import com.example.literalura.model.Livro;
import com.example.literalura.DTO.DadosAutor;
import com.example.literalura.DTO.DadosLivro;
import com.example.literalura.integracao.Cliente;
import com.example.literalura.repository.AutorRepository;
import com.example.literalura.repository.LivroRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class LivroService {

    private final Cliente clienteGutendex;
    private final LivroRepository repositorioLivro;
    private final AutorRepository repositorioAutor;

    public LivroService(Cliente clienteGutendex, LivroRepository repositorioLivro, AutorRepository repositorioAutor) {
        this.clienteGutendex = clienteGutendex;
        this.repositorioLivro = repositorioLivro;
        this.repositorioAutor = repositorioAutor;
    }

    public Livro adicionarLivroNoBanco(String titulo) {
        Optional<DadosLivro> respostaLivro = clienteGutendex.obterLivroJsonPorTitulo(titulo);
        if (respostaLivro.isEmpty()) {
            System.out.println("--Livro não encontrado pela API Gutendex");
            return null;
        }

        DadosLivro livroDto = respostaLivro.get();
        Autor autor = verificarAutorRegistrado(livroDto);
        return verificarLivroRegistrado(livroDto, autor);
    }

    private Livro verificarLivroRegistrado(DadosLivro livroDto, Autor autor) {
        return repositorioLivro.findByTituloAndAutor(livroDto.titulo(), autor)
                .orElseGet(() -> {
                    var novoLivro = new Livro();
                    novoLivro.setTitulo(livroDto.titulo());
                    novoLivro.setIdioma(livroDto.idiomas().isEmpty() ? "desconhecido" : livroDto.idiomas().get(0));
                    novoLivro.setDownloads(livroDto.quantidadeDownloads());
                    novoLivro.setAutor(autor);
                    return repositorioLivro.save(novoLivro);
                });
    }

    private Autor verificarAutorRegistrado(DadosLivro livroDto) {
        DadosAutor autorDto = livroDto.autores().isEmpty() ? new DadosAutor("Desconhecido", null, null) : livroDto.autores().get(0);
        return repositorioAutor.findByNomeAndAnoNascimento(autorDto.nome(), autorDto.anoNascimento())
                .orElseGet(() -> {
                    var novoAutor = new Autor();
                    novoAutor.setNome(autorDto.nome());
                    novoAutor.setAnoNascimento(autorDto.anoNascimento());
                    novoAutor.setAnoFalecimento(autorDto.anoFalecimento());
                    return repositorioAutor.save(novoAutor);
                });
    }

    public List<Livro> obterLivrosRegistrados() {
        return repositorioLivro.findAll();
    }

    public List<Livro> obterLivrosPorIdioma(String idioma) {
        if (idioma == null || idioma.isBlank()) return List.of();
        return repositorioLivro.findByIdiomaIgnoreCase(idioma);
    }

    public List<Livro> obterTopLivros(int quantidadeLivros) {
        return repositorioLivro.findAll()
                .stream()
                .sorted(Comparator.comparingInt(Livro::getDownloads).reversed())
                .limit(quantidadeLivros)
                .toList();
    }
}
