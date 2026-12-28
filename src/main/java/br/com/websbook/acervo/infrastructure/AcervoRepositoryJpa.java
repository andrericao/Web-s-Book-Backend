package br.com.websbook.acervo.infrastructure;

import br.com.websbook.acervo.domain.AcervoRepository;
import br.com.websbook.acervo.domain.Capitulo;
import br.com.websbook.acervo.domain.Experiencia;
import br.com.websbook.acervo.domain.FiltroDeExperiencias;
import br.com.websbook.acervo.domain.Parte;
import br.com.websbook.acervo.domain.Tema;
import br.com.websbook.shared.domain.Pagina;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

@Repository
class AcervoRepositoryJpa implements AcervoRepository {

    private static final char ESCAPE = '\\';

    private final ParteJpa partes;
    private final CapituloJpa capitulos;
    private final ExperienciaJpa experiencias;

    AcervoRepositoryJpa(ParteJpa partes, CapituloJpa capitulos, ExperienciaJpa experiencias) {
        this.partes = partes;
        this.capitulos = capitulos;
        this.experiencias = experiencias;
    }

    @Override
    public List<Parte> partes() {
        return partes.findAllByOrderByOrdem().stream().map(ParteEntity::paraDominio).toList();
    }

    @Override
    public List<Capitulo> capitulos(Tema tema) {
        var totais = experiencias.totaisPorCapitulo(tema.id()).stream().collect(Collectors.toMap(
                ExperienciaJpa.TotalPorCapitulo::getCapituloId, ExperienciaJpa.TotalPorCapitulo::getTotal));
        return capitulos.findByTemaOrderByOrdem(tema.id()).stream()
                .map(c -> c.paraDominio(totais.getOrDefault(c.id(), 0L).intValue()))
                .toList();
    }

    @Override
    public Pagina<Experiencia> experiencias(FiltroDeExperiencias filtro, int pagina, int tamanho) {
        var ordem = Sort.by(Sort.Order.desc("publicadaEm"), Sort.Order.asc("id"));
        var resultado = experiencias.findAll(especificacao(filtro), PageRequest.of(pagina, tamanho, ordem));
        return new Pagina<>(resultado.stream().map(ExperienciaEntity::paraDominio).toList(),
                pagina, tamanho, resultado.getTotalElements());
    }

    @Override
    public Optional<Experiencia> experiencia(UUID id) {
        return experiencias.findById(id).map(ExperienciaEntity::paraDominio);
    }

    private static Specification<ExperienciaEntity> especificacao(FiltroDeExperiencias filtro) {
        return (experiencia, consulta, cb) -> {
            var condicoes = new ArrayList<Predicate>();
            if (filtro.tema() != null) {
                condicoes.add(cb.equal(experiencia.get("capitulo").get("tema"), filtro.tema().id()));
            }
            if (filtro.capituloId() != null) {
                condicoes.add(cb.equal(experiencia.get("capitulo").get("id"), filtro.capituloId()));
            }
            if (filtro.termo() != null && !filtro.termo().isBlank()) {
                var padrao = "%" + literal(filtro.termo().strip().toLowerCase(Locale.ROOT)) + "%";
                condicoes.add(cb.or(Stream.of("titulo", "historia", "ensinamentos", "licao")
                        .map(campo -> cb.like(cb.lower(experiencia.get(campo)), padrao, ESCAPE))
                        .toArray(Predicate[]::new)));
            }
            return cb.and(condicoes.toArray(Predicate[]::new));
        };
    }

    /** Faz % e _ digitados pela pessoa valerem como texto. */
    private static String literal(String termo) {
        return termo.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
