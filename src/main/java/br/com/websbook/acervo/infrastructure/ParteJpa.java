package br.com.websbook.acervo.infrastructure;

import java.util.List;
import org.springframework.data.repository.Repository;

interface ParteJpa extends Repository<ParteEntity, String> {

    List<ParteEntity> findAllByOrderByOrdem();
}
