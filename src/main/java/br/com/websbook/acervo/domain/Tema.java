package br.com.websbook.acervo.domain;

import br.com.websbook.shared.domain.NaoEncontradoException;
import java.util.Arrays;
import java.util.Optional;

public enum Tema {
    DINHEIRO("dinheiro"),
    CARREIRA("carreira"),
    FAMILIA("familia"),
    RELACIONAMENTOS("relacionamentos"),
    SAUDE_EMOCIONAL("saude-emocional"),
    ESTUDOS("estudos");

    private final String id;

    Tema(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<Tema> buscar(String id) {
        return Arrays.stream(values()).filter(t -> t.id.equals(id)).findFirst();
    }

    public static Tema de(String id) {
        return buscar(id).orElseThrow(NaoEncontradoException::new);
    }
}
