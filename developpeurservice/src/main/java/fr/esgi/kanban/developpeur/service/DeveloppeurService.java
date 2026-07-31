package fr.esgi.kanban.developpeur.service;

import fr.esgi.kanban.developpeur.service.dto.DeveloppeurDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link fr.esgi.kanban.developpeur.domain.Developpeur}.
 */
public interface DeveloppeurService {
    /**
     * Save a developpeur.
     *
     * @param developpeurDTO the entity to save.
     * @return the persisted entity.
     */
    DeveloppeurDTO save(DeveloppeurDTO developpeurDTO);

    /**
     * Updates a developpeur.
     *
     * @param developpeurDTO the entity to update.
     * @return the persisted entity.
     */
    DeveloppeurDTO update(DeveloppeurDTO developpeurDTO);

    /**
     * Partially updates a developpeur.
     *
     * @param developpeurDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<DeveloppeurDTO> partialUpdate(DeveloppeurDTO developpeurDTO);

    /**
     * Get all the developpeurs.
     *
     * @return the list of entities.
     */
    List<DeveloppeurDTO> findAll();

    /**
     * Get the "id" developpeur.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<DeveloppeurDTO> findOne(Long id);

    /**
     * Delete the "id" developpeur.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
