package fr.esgi.kanban.app.service.mapper;

import fr.esgi.kanban.app.domain.Colonne;
import fr.esgi.kanban.app.domain.Tache;
import fr.esgi.kanban.app.domain.TypeTache;
import fr.esgi.kanban.app.service.dto.ColonneDTO;
import fr.esgi.kanban.app.service.dto.TacheDTO;
import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tache} and its DTO {@link TacheDTO}.
 */
@Mapper(componentModel = "spring")
public interface TacheMapper extends EntityMapper<TacheDTO, Tache> {
    @Mapping(target = "typeTache", source = "typeTache", qualifiedByName = "typeTacheId")
    @Mapping(target = "colonne", source = "colonne", qualifiedByName = "colonneId")
    TacheDTO toDto(Tache s);

    @Named("typeTacheId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    TypeTacheDTO toDtoTypeTacheId(TypeTache typeTache);

    @Named("colonneId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ColonneDTO toDtoColonneId(Colonne colonne);
}
