package fr.esgi.kanban.developpeur.repository;

import fr.esgi.kanban.developpeur.domain.Developpeur;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Developpeur entity.
 */
@SuppressWarnings("unused")
@Repository
public interface DeveloppeurRepository extends JpaRepository<Developpeur, Long> {}
