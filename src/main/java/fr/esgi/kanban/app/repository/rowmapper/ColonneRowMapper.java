package fr.esgi.kanban.app.repository.rowmapper;

import fr.esgi.kanban.app.domain.Colonne;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link Colonne}, with proper type conversions.
 */
@Service
public class ColonneRowMapper implements BiFunction<Row, String, Colonne> {

    private final ColumnConverter converter;

    public ColonneRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link Colonne} stored in the database.
     */
    @Override
    public Colonne apply(Row row, String prefix) {
        Colonne entity = new Colonne();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setNom(converter.fromRow(row, prefix + "_nom", String.class));
        return entity;
    }
}
