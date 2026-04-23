package fr.esgi.kanban.app.service;

import fr.esgi.kanban.app.service.dto.DeveloppeurDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link fr.esgi.kanban.app.domain.Developpeur}.
 */
public interface DeveloppeurService {
    /**
     * Save a developpeur.
     *
     * @param developpeurDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<DeveloppeurDTO> save(DeveloppeurDTO developpeurDTO);

    /**
     * Updates a developpeur.
     *
     * @param developpeurDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<DeveloppeurDTO> update(DeveloppeurDTO developpeurDTO);

    /**
     * Partially updates a developpeur.
     *
     * @param developpeurDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<DeveloppeurDTO> partialUpdate(DeveloppeurDTO developpeurDTO);

    /**
     * Get all the developpeurs.
     *
     * @return the list of entities.
     */
    Flux<DeveloppeurDTO> findAll();

    /**
     * Returns the number of developpeurs available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" developpeur.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<DeveloppeurDTO> findOne(Long id);

    /**
     * Delete the "id" developpeur.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
