package fr.esgi.kanban.app.service.mapper;

import fr.esgi.kanban.app.domain.TypeTache;
import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TypeTache} and its DTO {@link TypeTacheDTO}.
 */
@Mapper(componentModel = "spring")
public interface TypeTacheMapper extends EntityMapper<TypeTacheDTO, TypeTache> {}
