package com.example.literalura.integracao;

import com.example.literalura.DTO.Dados;
import com.example.literalura.DTO.DadosLivro;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

@Component
public class Cliente {

    private final WebClient webClient = WebClient.builder()
            .baseUrl("https://gutendex.com")
            .build();

    public Optional<DadosLivro> obterLivroJsonPorTitulo(String titulo) {
        Dados resposta = webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/books")
                        .queryParam("search", titulo)
                        .build())
                .retrieve()
                .bodyToMono(Dados.class)
                .block();

        if (resposta == null || resposta.results() == null || resposta.results().isEmpty()) {
            return Optional.empty();
        }
        // pega o primeiro resultado relevante
        return Optional.of(resposta.results().get(0));
    }
}
