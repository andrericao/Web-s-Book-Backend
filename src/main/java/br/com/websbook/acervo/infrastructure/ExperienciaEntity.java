package br.com.websbook.acervo.infrastructure;

import br.com.websbook.acervo.domain.Autor;
import br.com.websbook.acervo.domain.Experiencia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "experiencia")
class ExperienciaEntity {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "capitulo_id")
    private CapituloEntity capitulo;

    @Column(name = "revisao_id")
    private UUID revisaoId;
    private String titulo;
    private String historia;
    private String ensinamentos;
    private String licao;
    private String idioma;
    private boolean anonimo;

    @Column(name = "publicada_em")
    private Instant publicadaEm;

    Experiencia paraDominio() {
        // Ainda não há contas: nome e id do autor chegam com a entrega 1.
        return new Experiencia(id, capitulo.tema(), capitulo.id(), revisaoId, titulo, historia, ensinamentos,
                licao, idioma, new Autor(anonimo, null, null), publicadaEm);
    }
}
