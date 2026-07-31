package fr.esgi.kanban.tache.repository;

import fr.esgi.kanban.tache.domain.Colonne;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Colonne entity.
 */
@SuppressWarnings("unused")
@Repository
public interface ColonneRepository extends JpaRepository<Colonne, Long> {}
