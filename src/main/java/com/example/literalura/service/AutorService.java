package com.example.literalura.service;

import com.example.literalura.model.Autor;
import com.example.literalura.repository.AutorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AutorService {

    private final AutorRepository repositorioAutor;

    public AutorService(AutorRepository repositorioAutor) {
        this.repositorioAutor = repositorioAutor;
    }

    public List<Autor> obterTodosAutores() {
        return repositorioAutor.findAll();
    }

    public List<Autor> obterAutoresVivosNoAno(int ano) {
        return repositorioAutor.autoresVivosNoAno(repositorioAutor.findAll(), ano);
    }

    public List<Autor> obterAutoresPorNome(String nome) {
        return repositorioAutor.findAll().stream()
                .filter(a -> a.getNome() != null && a.getNome().toLowerCase().contains(nome.toLowerCase()))
                .toList();
    }
}

