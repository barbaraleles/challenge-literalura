package com.example.literalura.DTO;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.util.List;


public record Dados(Integer count,
                    List<DadosLivro> results) {
}
