package br.com.websbook.acervo.interfaces;

import br.com.websbook.acervo.domain.Autor;
import br.com.websbook.acervo.domain.Capitulo;
import br.com.websbook.acervo.domain.Experiencia;
import br.com.websbook.acervo.domain.Selo;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Formatos de openapi.yaml. */
final class Respostas {

    private Respostas() {
    }

    record ParteResposta(String tema, String nome, boolean disponivel) {
    }

    record CapituloResposta(UUID id, String tema, String titulo, int totalExperiencias) {

        static CapituloResposta de(Capitulo c) {
            return new CapituloResposta(c.id(), c.tema().id(), c.titulo(), c.totalExperiencias());
        }
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record AutorResposta(boolean anonimo, UUID id, String nome) {

        static AutorResposta de(Autor a) {
            return new AutorResposta(a.anonimo(), a.id(), a.nome());
        }
    }

    record Resumo(UUID id, String tema, UUID capituloId, String titulo, String licao, AutorResposta autor,
            List<Selo> selos, Instant publicadaEm) {

        static Resumo de(Experiencia e) {
            return new Resumo(e.id(), e.tema().id(), e.capituloId(), e.titulo(), e.licao(),
                    AutorResposta.de(e.autor()), e.selos(), e.publicadaEm());
        }
    }

    /** A média de estrelas fica de fora enquanto ninguém avaliou. */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    record Numeros(long visualizacoes, Double mediaEstrelas, long assinaturas, long comentarios) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record ExperienciaResposta(UUID id, String tema, UUID capituloId, String titulo, String licao,
            AutorResposta autor, List<Selo> selos, Instant publicadaEm, UUID revisaoId, String historia,
            String ensinamentos, String idioma, Numeros numeros) {

        static ExperienciaResposta de(Experiencia e) {
            // Contagens zeradas até existirem os contextos de confiança e mentoria.
            return new ExperienciaResposta(e.id(), e.tema().id(), e.capituloId(), e.titulo(), e.licao(),
                    AutorResposta.de(e.autor()), e.selos(), e.publicadaEm(), e.revisaoId(), e.historia(),
                    e.ensinamentos(), e.idioma(), new Numeros(0, null, 0, 0));
        }
    }
}
