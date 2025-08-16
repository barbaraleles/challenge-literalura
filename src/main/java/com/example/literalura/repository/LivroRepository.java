package com.example.literalura.repository;

import com.example.literalura.model.Livro;
import com.example.literalura.model.Autor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LivroRepository extends JpaRepository<Livro, Long> {
    Optional<Livro> findByTituloAndAutor(String titulo, Autor autor);
    List<Livro> findByIdiomaIgnoreCase(String idioma);
}
