package fr.esgi.kanban.app.repository;

import fr.esgi.kanban.app.domain.Colonne;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Colonne entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ColonneRepository extends ReactiveCrudRepository<Colonne, Long>, ColonneRepositoryInternal {
    @Override
    <S extends Colonne> Mono<S> save(S entity);

    @Override
    Flux<Colonne> findAll();

    @Override
    Mono<Colonne> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface ColonneRepositoryInternal {
    <S extends Colonne> Mono<S> save(S entity);

    Flux<Colonne> findAllBy(Pageable pageable);

    Flux<Colonne> findAll();

    Mono<Colonne> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Colonne> findAllBy(Pageable pageable, Criteria criteria);
}
