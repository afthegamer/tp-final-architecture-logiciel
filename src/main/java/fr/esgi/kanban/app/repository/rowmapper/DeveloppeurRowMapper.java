package fr.esgi.kanban.app.repository.rowmapper;

import fr.esgi.kanban.app.domain.Developpeur;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Developpeur}, with proper type conversions.
 */
@Service
public class DeveloppeurRowMapper implements BiFunction<Row, String, Developpeur> {

    private final ColumnConverter converter;

    public DeveloppeurRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Developpeur} stored in the database.
     */
    @Override
    public Developpeur apply(Row row, String prefix) {
        Developpeur entity = new Developpeur();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setPrenom(converter.fromRow(row, prefix + "_prenom", String.class));
        entity.setNom(converter.fromRow(row, prefix + "_nom", String.class));
        entity.setEmail(converter.fromRow(row, prefix + "_email", String.class));
        return entity;
    }
}
