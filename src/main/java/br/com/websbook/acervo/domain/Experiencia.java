package br.com.websbook.acervo.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record Experiencia(
        UUID id,
        Tema tema,
        UUID capituloId,
        UUID revisaoId,
        String titulo,
        String historia,
        String ensinamentos,
        String licao,
        String idioma,
        Autor autor,
        Instant publicadaEm) {

    /** Toda experiência publicada tem o selo Vivência; os demais dependem das pessoas. */
    public List<Selo> selos() {
        return List.of(Selo.VIVENCIA);
    }
}
