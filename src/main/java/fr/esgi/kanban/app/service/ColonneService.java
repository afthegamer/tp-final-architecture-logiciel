package fr.esgi.kanban.app.service;

import fr.esgi.kanban.app.service.dto.ColonneDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Interface for managing {@link fr.esgi.kanban.app.domain.Colonne}.
 */
public interface ColonneService {
    /**
     * Save a colonne.
     *
     * @param colonneDTO the entity to save.
     * @return the persisted entity.
     */
    Mono<ColonneDTO> save(ColonneDTO colonneDTO);

    /**
     * Updates a colonne.
     *
     * @param colonneDTO the entity to update.
     * @return the persisted entity.
     */
    Mono<ColonneDTO> update(ColonneDTO colonneDTO);

    /**
     * Partially updates a colonne.
     *
     * @param colonneDTO the entity to update partially.
     * @return the persisted entity.
     */
    Mono<ColonneDTO> partialUpdate(ColonneDTO colonneDTO);

    /**
     * Get all the colonnes.
     *
     * @return the list of entities.
     */
    Flux<ColonneDTO> findAll();

    /**
     * Returns the number of colonnes available.
     * @return the number of entities in the database.
     *
     */
    Mono<Long> countAll();

    /**
     * Get the "id" colonne.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Mono<ColonneDTO> findOne(Long id);

    /**
     * Delete the "id" colonne.
     *
     * @param id the id of the entity.
     * @return a Mono to signal the deletion
     */
    Mono<Void> delete(Long id);
}
