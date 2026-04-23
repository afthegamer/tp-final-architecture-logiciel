package fr.esgi.kanban.app.repository.rowmapper;

import fr.esgi.kanban.app.domain.Tache;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Tache}, with proper type conversions.
 */
@Service
public class TacheRowMapper implements BiFunction<Row, String, Tache> {

    private final ColumnConverter converter;

    public TacheRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Tache} stored in the database.
     */
    @Override
    public Tache apply(Row row, String prefix) {
        Tache entity = new Tache();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setIntitule(converter.fromRow(row, prefix + "_intitule", String.class));
        entity.setDateCreation(converter.fromRow(row, prefix + "_date_creation", LocalDate.class));
        entity.setNbHeuresEstimees(converter.fromRow(row, prefix + "_nb_heures_estimees", Integer.class));
        entity.setNbHeuresReelles(converter.fromRow(row, prefix + "_nb_heures_reelles", Integer.class));
        entity.setDeveloppeurId(converter.fromRow(row, prefix + "_developpeur_id", Long.class));
        entity.setProjetId(converter.fromRow(row, prefix + "_projet_id", Long.class));
        entity.setTypeTacheId(converter.fromRow(row, prefix + "_type_tache_id", Long.class));
        entity.setColonneId(converter.fromRow(row, prefix + "_colonne_id", Long.class));
        return entity;
    }
}
