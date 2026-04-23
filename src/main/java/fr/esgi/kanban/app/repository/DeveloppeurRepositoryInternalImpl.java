package fr.esgi.kanban.app.repository;

import fr.esgi.kanban.app.domain.Developpeur;
import fr.esgi.kanban.app.repository.rowmapper.DeveloppeurRowMapper;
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
 * Spring Data R2DBC custom repository implementation for the Developpeur entity.
 */
@SuppressWarnings("unused")
class DeveloppeurRepositoryInternalImpl extends SimpleR2dbcRepository<Developpeur, Long> implements DeveloppeurRepositoryInternal {

    private final DatabaseClient db;
    private final R2dbcEntityTemplate r2dbcEntityTemplate;
    private final EntityManager entityManager;

    private final DeveloppeurRowMapper developpeurMapper;

    private static final Table entityTable = Table.aliased("developpeur", EntityManager.ENTITY_ALIAS);

    public DeveloppeurRepositoryInternalImpl(
        R2dbcEntityTemplate template,
        EntityManager entityManager,
        DeveloppeurRowMapper developpeurMapper,
        R2dbcEntityOperations entityOperations,
        R2dbcConverter converter
    ) {
        super(
            new MappingRelationalEntityInformation(converter.getMappingContext().getRequiredPersistentEntity(Developpeur.class)),
            entityOperations,
            converter
        );
        this.db = template.getDatabaseClient();
        this.r2dbcEntityTemplate = template;
        this.entityManager = entityManager;
        this.developpeurMapper = developpeurMapper;
    }

    @Override
    public Flux<Developpeur> findAllBy(Pageable pageable) {
        return createQuery(pageable, null).all();
    }

    RowsFetchSpec<Developpeur> createQuery(Pageable pageable, Condition whereClause) {
        List<Expression> columns = DeveloppeurSqlHelper.getColumns(entityTable, EntityManager.ENTITY_ALIAS);
        SelectFromAndJoin selectFrom = Select.builder().select(columns).from(entityTable);
        // we do not support Criteria here for now as of https://github.com/jhipster/generator-jhipster/issues/18269
        String select = entityManager.createSelect(selectFrom, Developpeur.class, pageable, whereClause);
        return db.sql(select).map(this::process);
    }

    @Override
    public Flux<Developpeur> findAll() {
        return findAllBy(null);
    }

    @Override
    public Mono<Developpeur> findById(Long id) {
        Comparison whereClause = Conditions.isEqual(entityTable.column("id"), Conditions.just(id.toString()));
        return createQuery(null, whereClause).one();
    }

    private Developpeur process(Row row, RowMetadata metadata) {
        Developpeur entity = developpeurMapper.apply(row, "e");
        return entity;
    }

    @Override
    public <S extends Developpeur> Mono<S> save(S entity) {
        return super.save(entity);
    }
}
