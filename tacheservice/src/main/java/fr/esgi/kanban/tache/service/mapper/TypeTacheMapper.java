package fr.esgi.kanban.tache.service.mapper;

import fr.esgi.kanban.tache.domain.TypeTache;
import fr.esgi.kanban.tache.service.dto.TypeTacheDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link TypeTache} and its DTO {@link TypeTacheDTO}.
 */
@Mapper(componentModel = "spring")
public interface TypeTacheMapper extends EntityMapper<TypeTacheDTO, TypeTache> {}
