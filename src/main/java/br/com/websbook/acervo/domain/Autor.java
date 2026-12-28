package br.com.websbook.acervo.domain;

import java.util.UUID;

/** Autor anônimo não carrega id nem nome: a regra vale desde o domínio. */
public record Autor(boolean anonimo, UUID id, String nome) {

    public Autor {
        if (anonimo) {
            id = null;
            nome = null;
        }
    }
}
