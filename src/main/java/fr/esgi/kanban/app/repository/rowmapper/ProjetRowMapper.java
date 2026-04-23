package fr.esgi.kanban.app.repository.rowmapper;

import fr.esgi.kanban.app.domain.Projet;
import io.r2dbc.spi.Row;
import java.time.LocalDate;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Projet}, with proper type conversions.
 */
@Service
public class ProjetRowMapper implements BiFunction<Row, String, Projet> {

    private final ColumnConverter converter;

    public ProjetRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Projet} stored in the database.
     */
    @Override
    public Projet apply(Row row, String prefix) {
        Projet entity = new Projet();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setNom(converter.fromRow(row, prefix + "_nom", String.class));
        entity.setCode(converter.fromRow(row, prefix + "_code", String.class));
        entity.setDateHeureCreation(converter.fromRow(row, prefix + "_date_heure_creation", LocalDate.class));
        entity.setDateHeureLivraison(converter.fromRow(row, prefix + "_date_heure_livraison", LocalDate.class));
        return entity;
    }
}
