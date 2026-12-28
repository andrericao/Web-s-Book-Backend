package br.com.websbook.acervo.domain;

import java.util.UUID;

public record Capitulo(UUID id, Tema tema, String titulo, int totalExperiencias) {
}
