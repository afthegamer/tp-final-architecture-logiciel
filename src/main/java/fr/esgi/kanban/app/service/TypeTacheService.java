package fr.esgi.kanban.app.service;

import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link fr.esgi.kanban.app.domain.TypeTache}.
 */
public interface TypeTacheService {
    /**
     * Save a typeTache.
     *
     * @param typeTacheDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<TypeTacheDTO> save(TypeTacheDTO typeTacheDTO);

    /**
     * Updates a typeTache.
     *
     * @param typeTacheDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<TypeTacheDTO> update(TypeTacheDTO typeTacheDTO);

    /**
     * Partially updates a typeTache.
     *
     * @param typeTacheDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<TypeTacheDTO> partialUpdate(TypeTacheDTO typeTacheDTO);

    /**
     * Get all the typeTaches.
     *
     * @return the list of entities.
     */
    Flux<TypeTacheDTO> findAll();

    /**
     * Returns the number of typeTaches available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" typeTache.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<TypeTacheDTO> findOne(Long id);

    /**
     * Delete the "id" typeTache.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
