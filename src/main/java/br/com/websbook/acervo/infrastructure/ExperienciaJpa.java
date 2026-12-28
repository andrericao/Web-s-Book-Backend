package br.com.websbook.acervo.infrastructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

interface ExperienciaJpa
        extends Repository<ExperienciaEntity, UUID>, JpaSpecificationExecutor<ExperienciaEntity> {

    @Override
    @EntityGraph(attributePaths = "capitulo")
    Page<ExperienciaEntity> findAll(Specification<ExperienciaEntity> filtro, Pageable pagina);

    @EntityGraph(attributePaths = "capitulo")
    Optional<ExperienciaEntity> findById(UUID id);

    @Query("""
            select e.capitulo.id as capituloId, count(e) as total
            from ExperienciaEntity e
            where e.capitulo.tema = :tema
            group by e.capitulo.id""")
    List<TotalPorCapitulo> totaisPorCapitulo(String tema);

    interface TotalPorCapitulo {
        UUID getCapituloId();

        long getTotal();
    }
}
