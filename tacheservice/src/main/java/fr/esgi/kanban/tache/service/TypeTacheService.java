package fr.esgi.kanban.tache.service;

import fr.esgi.kanban.tache.service.dto.TypeTacheDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link fr.esgi.kanban.tache.domain.TypeTache}.
 */
public interface TypeTacheService {
    /**
     * Save a typeTache.
     *
     * @param typeTacheDTO the entity to save.
     * @return the persisted entity.
     */
    TypeTacheDTO save(TypeTacheDTO typeTacheDTO);

    /**
     * Updates a typeTache.
     *
     * @param typeTacheDTO the entity to update.
     * @return the persisted entity.
     */
    TypeTacheDTO update(TypeTacheDTO typeTacheDTO);

    /**
     * Partially updates a typeTache.
     *
     * @param typeTacheDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<TypeTacheDTO> partialUpdate(TypeTacheDTO typeTacheDTO);

    /**
     * Get all the typeTaches.
     *
     * @return the list of entities.
     */
    List<TypeTacheDTO> findAll();

    /**
     * Get the "id" typeTache.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<TypeTacheDTO> findOne(Long id);

    /**
     * Delete the "id" typeTache.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
