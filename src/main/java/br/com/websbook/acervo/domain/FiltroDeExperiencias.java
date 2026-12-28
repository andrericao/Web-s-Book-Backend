package br.com.websbook.acervo.domain;

import java.util.UUID;

/** Campos nulos não filtram. */
public record FiltroDeExperiencias(Tema tema, UUID capituloId, String termo) {
}
