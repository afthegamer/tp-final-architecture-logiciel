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

    /**
     * Re-synchronizes the persisted foreign keys with the transient relation objects.
     *
     * <p>{@code typeTache} and {@code colonne} are {@code @Transient}: only {@code typeTacheId} and
     * {@code colonneId} reach the database, and {@link Tache#setTypeTache} / {@link Tache#setColonne} are the
     * only places that keep them in step. {@code partialUpdate} updates the nested object in place instead of
     * calling those setters, so without this hook a PATCH would return the new relation while the row kept the
     * old foreign key. Harmless on {@code toEntity}, which already goes through the setters.
     */
    @AfterMapping
    default void syncRelationIds(@MappingTarget Tache tache) {
        tache.setTypeTache(tache.getTypeTache());
        tache.setColonne(tache.getColonne());
    }
}
