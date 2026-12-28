package br.com.websbook.acervo.domain;

import br.com.websbook.shared.domain.Pagina;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcervoRepository {

    List<Parte> partes();

    List<Capitulo> capitulos(Tema tema);

    Pagina<Experiencia> experiencias(FiltroDeExperiencias filtro, int pagina, int tamanho);

    Optional<Experiencia> experiencia(UUID id);
}
