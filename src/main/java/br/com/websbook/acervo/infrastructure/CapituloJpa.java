package br.com.websbook.acervo.infrastructure;

import java.util.List;
import java.util.UUID;
import org.springframework.data.repository.Repository;

interface CapituloJpa extends Repository<CapituloEntity, UUID> {

    List<CapituloEntity> findByTemaOrderByOrdem(String tema);
}
