package fr.esgi.kanban.developpeur.service.mapper;

import fr.esgi.kanban.developpeur.domain.Developpeur;
import fr.esgi.kanban.developpeur.service.dto.DeveloppeurDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Developpeur} and its DTO {@link DeveloppeurDTO}.
 */
@Mapper(componentModel = "spring")
public interface DeveloppeurMapper extends EntityMapper<DeveloppeurDTO, Developpeur> {}
