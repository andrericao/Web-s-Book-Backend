package br.com.websbook.shared.domain;

import java.util.List;
import java.util.function.Function;

public record Pagina<T>(List<T> itens, int pagina, int tamanho, long total) {

    public <R> Pagina<R> map(Function<T, R> conversao) {
        return new Pagina<>(itens.stream().map(conversao).toList(), pagina, tamanho, total);
    }
}
