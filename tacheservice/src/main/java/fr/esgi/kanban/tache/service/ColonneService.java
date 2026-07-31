package fr.esgi.kanban.tache.service;

import fr.esgi.kanban.tache.service.dto.ColonneDTO;
import java.util.List;
import java.util.Optional;

/**
 * Service Interface for managing {@link fr.esgi.kanban.tache.domain.Colonne}.
 */
public interface ColonneService {
    /**
     * Save a colonne.
     *
     * @param colonneDTO the entity to save.
     * @return the persisted entity.
     */
    ColonneDTO save(ColonneDTO colonneDTO);

    /**
     * Updates a colonne.
     *
     * @param colonneDTO the entity to update.
     * @return the persisted entity.
     */
    ColonneDTO update(ColonneDTO colonneDTO);

    /**
     * Partially updates a colonne.
     *
     * @param colonneDTO the entity to update partially.
     * @return the persisted entity.
     */
    Optional<ColonneDTO> partialUpdate(ColonneDTO colonneDTO);

    /**
     * Get all the colonnes.
     *
     * @return the list of entities.
     */
    List<ColonneDTO> findAll();

    /**
     * Get the "id" colonne.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    Optional<ColonneDTO> findOne(Long id);

    /**
     * Delete the "id" colonne.
     *
     * @param id the id of the entity.
     */
    void delete(Long id);
}
