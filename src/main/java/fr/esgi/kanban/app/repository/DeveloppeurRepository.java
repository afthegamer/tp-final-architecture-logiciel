package fr.esgi.kanban.app.repository;

import fr.esgi.kanban.app.domain.Developpeur;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Developpeur entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DeveloppeurRepository extends ReactiveCrudRepository<Developpeur, Long>, DeveloppeurRepositoryInternal {
    @Override
    <S extends Developpeur> Mono<S> save(S entity);

    @Override
    Flux<Developpeur> findAll();

    @Override
    Mono<Developpeur> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface DeveloppeurRepositoryInternal {
    <S extends Developpeur> Mono<S> save(S entity);

    Flux<Developpeur> findAllBy(Pageable pageable);

    Flux<Developpeur> findAll();

    Mono<Developpeur> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Developpeur> findAllBy(Pageable pageable, Criteria criteria);
}
