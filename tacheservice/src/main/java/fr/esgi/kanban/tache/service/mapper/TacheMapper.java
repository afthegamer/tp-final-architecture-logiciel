package fr.esgi.kanban.tache.service.mapper;

import fr.esgi.kanban.tache.domain.Colonne;
import fr.esgi.kanban.tache.domain.Tache;
import fr.esgi.kanban.tache.domain.TypeTache;
import fr.esgi.kanban.tache.service.dto.ColonneDTO;
import fr.esgi.kanban.tache.service.dto.TacheDTO;
import fr.esgi.kanban.tache.service.dto.TypeTacheDTO;
import org.mapstruct.*;

/**
 * Mapper for the entity {@link Tache} and its DTO {@link TacheDTO}.
 */
@Mapper(componentModel = "spring")
public interface TacheMapper extends EntityMapper<TacheDTO, Tache> {
    @Mapping(target = "typeTache", source = "typeTache", qualifiedByName = "typeTacheNom")
    @Mapping(target = "colonne", source = "colonne", qualifiedByName = "colonneNom")
    TacheDTO toDto(Tache s);

    @Named("typeTacheNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    TypeTacheDTO toDtoTypeTacheNom(TypeTache typeTache);

    @Named("colonneNom")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    @Mapping(target = "nom", source = "nom")
    ColonneDTO toDtoColonneNom(Colonne colonne);
}
