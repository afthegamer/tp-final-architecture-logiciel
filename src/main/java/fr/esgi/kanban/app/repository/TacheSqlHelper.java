package fr.esgi.kanban.app.repository;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.relational.core.sql.Column;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Table;

public class TacheSqlHelper {

    public static List<Expression> getColumns(Table table, String columnPrefix) {
        List<Expression> columns = new ArrayList<>();
        columns.add(Column.aliased("id", table, columnPrefix + "_id"));
        columns.add(Column.aliased("intitule", table, columnPrefix + "_intitule"));
        columns.add(Column.aliased("date_creation", table, columnPrefix + "_date_creation"));
        columns.add(Column.aliased("nb_heures_estimees", table, columnPrefix + "_nb_heures_estimees"));
        columns.add(Column.aliased("nb_heures_reelles", table, columnPrefix + "_nb_heures_reelles"));
        columns.add(Column.aliased("developpeur_id", table, columnPrefix + "_developpeur_id"));
        columns.add(Column.aliased("projet_id", table, columnPrefix + "_projet_id"));

        columns.add(Column.aliased("type_tache_id", table, columnPrefix + "_type_tache_id"));
        columns.add(Column.aliased("colonne_id", table, columnPrefix + "_colonne_id"));
        return columns;
    }
}
