package fr.esgi.kanban.app.service;

import fr.esgi.kanban.app.service.dto.TacheDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link fr.esgi.kanban.app.domain.Tache}.
 */
public interface TacheService {
    /**
     * Save a tache.
     *
     * @param tacheDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<TacheDTO> save(TacheDTO tacheDTO);

    /**
     * Updates a tache.
     *
     * @param tacheDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<TacheDTO> update(TacheDTO tacheDTO);

    /**
     * Partially updates a tache.
     *
     * @param tacheDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<TacheDTO> partialUpdate(TacheDTO tacheDTO);

    /**
     * Get all the taches.
     *
     * @return the list of entities.
     */
    Flux<TacheDTO> findAll();

    /**
     * Returns the number of taches available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" tache.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<TacheDTO> findOne(Long id);

    /**
     * Delete the "id" tache.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
