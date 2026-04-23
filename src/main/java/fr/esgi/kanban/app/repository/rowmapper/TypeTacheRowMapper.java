package fr.esgi.kanban.app.repository.rowmapper;

import fr.esgi.kanban.app.domain.TypeTache;
import io.r2dbc.spi.Row;
import java.util.function.BiFunction;
import org.springframework.stereotype.Service;

/**
 * Converter between {@link Row} to {@link TypeTache}, with proper type conversions.
 */
@Service
public class TypeTacheRowMapper implements BiFunction<Row, String, TypeTache> {

    private final ColumnConverter converter;

    public TypeTacheRowMapper(ColumnConverter converter) {
        this.converter = converter;
    }

    /**
     * Take a {@link Row} and a column prefix, and extract all the fields.
     * @return the {@link TypeTache} stored in the database.
     */
    @Override
    public TypeTache apply(Row row, String prefix) {
        TypeTache entity = new TypeTache();
        entity.setId(converter.fromRow(row, prefix + "_id", Long.class));
        entity.setNom(converter.fromRow(row, prefix + "_nom", String.class));
        entity.setCouleur(converter.fromRow(row, prefix + "_couleur", String.class));
        return entity;
    }
}
