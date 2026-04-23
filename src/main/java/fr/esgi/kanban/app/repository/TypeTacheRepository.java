package fr.esgi.kanban.app.repository;

import fr.esgi.kanban.app.domain.TypeTache;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the TypeTache entity.
 */
@SuppressWarnings("unused")
@Repository
public interface TypeTacheRepository extends ReactiveCrudRepository<TypeTache, Long>, TypeTacheRepositoryInternal {
    @Override
    <S extends TypeTache> Mono<S> save(S entity);

    @Override
    Flux<TypeTache> findAll();

    @Override
    Mono<TypeTache> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface TypeTacheRepositoryInternal {
    <S extends TypeTache> Mono<S> save(S entity);

    Flux<TypeTache> findAllBy(Pageable pageable);

    Flux<TypeTache> findAll();

    Mono<TypeTache> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<TypeTache> findAllBy(Pageable pageable, Criteria criteria);
}
