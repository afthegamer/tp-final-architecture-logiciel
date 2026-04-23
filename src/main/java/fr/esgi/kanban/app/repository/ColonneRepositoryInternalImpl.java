package fr.esgi.kanban.app.repository;

import fr.esgi.kanban.app.domain.Colonne;
import fr.esgi.kanban.app.repository.rowmapper.ColonneRowMapper;
import io.r2dbc.spi.Row;
import io.r2dbc.spi.RowMetadata;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.r2dbc.convert.R2dbcConverter;
import org.springframework.data.r2dbc.core.R2dbcEntityOperations;
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate;
import org.springframework.data.r2dbc.repository.support.SimpleR2dbcRepository;
import org.springframework.data.relational.core.sql.Comparison;
import org.springframework.data.relational.core.sql.Condition;
import org.springframework.data.relational.core.sql.Conditions;
import org.springframework.data.relational.core.sql.Expression;
import org.springframework.data.relational.core.sql.Select;
import org.springframework.data.relational.core.sql.SelectBuilder.SelectFromAndJoin;
import org.springframework.data.relational.core.sql.Table;
import org.springframework.data.relational.repository.support.MappingRelationalEntityInformation;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.r2dbc.core.RowsFetchSpec;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Spring Data R2DBC custom repository implementation for the Colonne entity.
 */
@SuppressWarnings("unused")
class ColonneRepositoryInternalImpl extends SimpleR2dbcRepository<Colonne, Long> implements ColonneRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final ColonneRowMapper colonneMapper;

    private static final Table entityTable = Table.aliased("colonne", EntityManager.ENTITY_ALIAS);

    public ColonneRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        ColonneRowMapper colonneMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Colonne.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.colonneMapper = colonneMapper;
    }

    @Override
    public Flux<Colonne> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Colonne> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = ColonneSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        SelectFromAndJoin selectFrom = Select.builder().select(columns).from(entityTable);
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Colonne.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Colonne> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Colonne> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    private Colonne process(Row row, RowMetadata metadata) {
        Colonne entity = colonneMapper.apply(row, "e");
        return entity;
    }

    @Override
    public <S extends Colonne> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
