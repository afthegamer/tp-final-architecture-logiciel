package fr.esgi.kanban.app.service.mapper;

import fr.esgi.kanban.app.domain.Developpeur;
import fr.esgi.kanban.app.service.dto.DeveloppeurDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Developpeur} and its DTO {@link DeveloppeurDTO}.
 */
@Mapper(componentModel = "spring")
public interface DeveloppeurMapper extends EntityMapper<DeveloppeurDTO, Developpeur> {}
