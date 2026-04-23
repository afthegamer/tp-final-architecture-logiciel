package fr.esgi.kanban.app.service.mapper;

import fr.esgi.kanban.app.domain.Colonne;
import fr.esgi.kanban.app.service.dto.ColonneDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Colonne} and its DTO {@link ColonneDTO}.
 */
@Mapper(componentModel = "spring")
public interface ColonneMapper extends EntityMapper<ColonneDTO, Colonne> {}
