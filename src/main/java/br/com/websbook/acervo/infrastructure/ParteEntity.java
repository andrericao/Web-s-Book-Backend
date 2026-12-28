package br.com.websbook.acervo.infrastructure;

import br.com.websbook.acervo.domain.Parte;
import br.com.websbook.acervo.domain.Tema;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parte")
class ParteEntity {

    @Id
    private String tema;
    private int ordem;
    private boolean disponivel;

    Parte paraDominio() {
        return new Parte(Tema.de(tema), disponivel);
    }
}
