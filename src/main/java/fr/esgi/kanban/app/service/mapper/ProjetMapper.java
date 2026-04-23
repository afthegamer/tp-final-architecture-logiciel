package fr.esgi.kanban.app.service.mapper;

import fr.esgi.kanban.app.domain.Projet;
import fr.esgi.kanban.app.service.dto.ProjetDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Projet} and its DTO {@link ProjetDTO}.
 */
@Mapper(componentModel = "spring")
public interface ProjetMapper extends EntityMapper<ProjetDTO, Projet> {}
