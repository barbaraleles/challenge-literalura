package com.example.literalura.repository;

import com.example.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {
    Optional<Autor> findByNomeAndAnoNascimento(String nome, Integer anoNascimento);

    // autores vivos em um ano (nasc <= ano) e (falec == null ou falec >= ano)
    default List<Autor> autoresVivosNoAno(List<Autor> todos, int ano) {
        return todos.stream()
                .filter(a -> a.getAnoNascimento() != null && a.getAnoNascimento() <= ano)
                .filter(a -> a.getAnoFalecimento() == null || a.getAnoFalecimento() >= ano)
                .toList();
    }
}
