package fr.esgi.kanban.app.repository;

import fr.esgi.kanban.app.domain.Projet;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC repository for the Projet entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ProjetRepository extends ReactiveCrudRepository<Projet, Long>, ProjetRepositoryInternal {
    @Override
    <S extends Projet> Mono<S> save(S entity);

    @Override
    Flux<Projet> findAll();

    @Override
    Mono<Projet> findById(Long id);

    @Override
    Mono<Void> deleteById(Long id);
}

interface ProjetRepositoryInternal {
    <S extends Projet> Mono<S> save(S entity);

    Flux<Projet> findAllBy(Pageable pageable);

    Flux<Projet> findAll();

    Mono<Projet> findById(Long id);
    // this is not supported at the moment because of https://github.com/jhipster/generator-jhipster/issues/18269
    // Flux<Projet> findAllBy(Pageable pageable, Criteria criteria);
}
