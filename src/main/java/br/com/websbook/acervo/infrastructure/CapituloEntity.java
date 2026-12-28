package br.com.websbook.acervo.infrastructure;

import br.com.websbook.acervo.domain.Capitulo;
import br.com.websbook.acervo.domain.Tema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;

@Entity
@Table(name = "capitulo")
class CapituloEntity {

    @Id
    private UUID id;
    private String tema;
    private String titulo;
    private int ordem;

    UUID id() {
        return id;
    }

    Tema tema() {
        return Tema.de(tema);
    }

    Capitulo paraDominio(int totalExperiencias) {
        return new Capitulo(id, tema(), titulo, totalExperiencias);
    }
}
