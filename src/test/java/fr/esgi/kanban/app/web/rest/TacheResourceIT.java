package fr.esgi.kanban.app.web.rest;

import static fr.esgi.kanban.app.domain.TacheAsserts.*;
import static fr.esgi.kanban.app.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.app.IntegrationTest;
import fr.esgi.kanban.app.domain.Colonne;
import fr.esgi.kanban.app.domain.Tache;
import fr.esgi.kanban.app.domain.TypeTache;
import fr.esgi.kanban.app.repository.ColonneRepository;
import fr.esgi.kanban.app.repository.EntityManager;
import fr.esgi.kanban.app.repository.TacheRepository;
import fr.esgi.kanban.app.repository.TypeTacheRepository;
import fr.esgi.kanban.app.service.dto.ColonneDTO;
import fr.esgi.kanban.app.service.dto.TacheDTO;
import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
import fr.esgi.kanban.app.service.mapper.TacheMapper;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Integration tests for the {@link TacheResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser
class TacheResourceIT {

    private static final String DEFAULT_INTITULE = "AAAAAAAAAA";
    private static final String UPDATED_INTITULE = "BBBBBBBBBB";

    private static final LocalDate DEFAULT_DATE_CREATION = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_CREATION = LocalDate.now(ZoneId.systemDefault());

    private static final Integer DEFAULT_NB_HEURES_ESTIMEES = 5;
    private static final Integer UPDATED_NB_HEURES_ESTIMEES = 6;

    private static final Integer DEFAULT_NB_HEURES_REELLES = 1;
    private static final Integer UPDATED_NB_HEURES_REELLES = 2;

    private static final Long DEFAULT_DEVELOPPEUR_ID = 1L;
    private static final Long UPDATED_DEVELOPPEUR_ID = 2L;

    private static final Long DEFAULT_PROJET_ID = 1L;
    private static final Long UPDATED_PROJET_ID = 2L;

    private static final String ENTITY_API_URL = "/api/taches";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TacheRepository tacheRepository;

    @Autowired
    private TacheMapper tacheMapper;

    @Autowired
    private TypeTacheRepository typeTacheRepository;

    @Autowired
    private ColonneRepository colonneRepository;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Tache tache;

    private Tache insertedTache;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tache createEntity() {
        return new Tache()
            .intitule(DEFAULT_INTITULE)
            .dateCreation(DEFAULT_DATE_CREATION)
            .nbHeuresEstimees(DEFAULT_NB_HEURES_ESTIMEES)
            .nbHeuresReelles(DEFAULT_NB_HEURES_REELLES)
            .developpeurId(DEFAULT_DEVELOPPEUR_ID)
            .projetId(DEFAULT_PROJET_ID);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Tache createUpdatedEntity() {
        return new Tache()
            .intitule(UPDATED_INTITULE)
            .dateCreation(UPDATED_DATE_CREATION)
            .nbHeuresEstimees(UPDATED_NB_HEURES_ESTIMEES)
            .nbHeuresReelles(UPDATED_NB_HEURES_REELLES)
            .developpeurId(UPDATED_DEVELOPPEUR_ID)
            .projetId(UPDATED_PROJET_ID);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Tache.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        tache = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTache != null) {
            tacheRepository.delete(insertedTache).block();
            insertedTache = null;
        }
        deleteEntities(em);
    }

    @Test
    void createTache() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);
        var returnedTacheDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(TacheDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Tache in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTache = tacheMapper.toEntity(returnedTacheDTO);
        assertTacheUpdatableFieldsEquals(returnedTache, getPersistedTache(returnedTache));

        insertedTache = returnedTache;
    }

    @Test
    void createTacheWithExistingId() throws Exception {
        // Create the Tache with an existing ID
        tache.setId(1L);
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkIntituleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tache.setIntitule(null);

        // Create the Tache, which fails.
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkDateCreationIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tache.setDateCreation(null);

        // Create the Tache, which fails.
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkNbHeuresEstimeesIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tache.setNbHeuresEstimees(null);

        // Create the Tache, which fails.
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllTachesAsStream() {
        // Initialize the database
        tacheRepository.save(tache).block();

        List<Tache> tacheList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(TacheDTO.class)
            .getResponseBody()
            .map(tacheMapper::toEntity)
            .filter(tache::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(tacheList).isNotNull();
        assertThat(tacheList).hasSize(1);
        Tache testTache = tacheList.get(0);

        // Test fails because reactive api returns an empty object instead of null
        // assertTacheAllPropertiesEquals(tache, testTache);
        assertTacheUpdatableFieldsEquals(tache, testTache);
    }

    @Test
    void getAllTaches() {
        // Initialize the database
        insertedTache = tacheRepository.save(tache).block();

        // Get all the tacheList
        webTestClient
            .get()
            .uri(ENTITY_API_URL + "?sort=id,desc")
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.[*].id")
            .value(hasItem(tache.getId().intValue()))
            .jsonPath("$.[*].intitule")
            .value(hasItem(DEFAULT_INTITULE))
            .jsonPath("$.[*].dateCreation")
            .value(hasItem(DEFAULT_DATE_CREATION.toString()))
            .jsonPath("$.[*].nbHeuresEstimees")
            .value(hasItem(DEFAULT_NB_HEURES_ESTIMEES))
            .jsonPath("$.[*].nbHeuresReelles")
            .value(hasItem(DEFAULT_NB_HEURES_REELLES))
            .jsonPath("$.[*].developpeurId")
            .value(hasItem(DEFAULT_DEVELOPPEUR_ID.intValue()))
            .jsonPath("$.[*].projetId")
            .value(hasItem(DEFAULT_PROJET_ID.intValue()));
    }

    @Test
    void getTache() {
        // Initialize the database
        insertedTache = tacheRepository.save(tache).block();

        // Get the tache
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, tache.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(tache.getId().intValue()))
            .jsonPath("$.intitule")
            .value(is(DEFAULT_INTITULE))
            .jsonPath("$.dateCreation")
            .value(is(DEFAULT_DATE_CREATION.toString()))
            .jsonPath("$.nbHeuresEstimees")
            .value(is(DEFAULT_NB_HEURES_ESTIMEES))
            .jsonPath("$.nbHeuresReelles")
            .value(is(DEFAULT_NB_HEURES_REELLES))
            .jsonPath("$.developpeurId")
            .value(is(DEFAULT_DEVELOPPEUR_ID.intValue()))
            .jsonPath("$.projetId")
            .value(is(DEFAULT_PROJET_ID.intValue()));
    }

    @Test
    void getNonExistingTache() {
        // Get the tache
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingTache() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.save(tache).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tache
        Tache updatedTache = tacheRepository.findById(tache.getId()).block();
        updatedTache
            .intitule(UPDATED_INTITULE)
            .dateCreation(UPDATED_DATE_CREATION)
            .nbHeuresEstimees(UPDATED_NB_HEURES_ESTIMEES)
            .nbHeuresReelles(UPDATED_NB_HEURES_REELLES)
            .developpeurId(UPDATED_DEVELOPPEUR_ID)
            .projetId(UPDATED_PROJET_ID);
        TacheDTO tacheDTO = tacheMapper.toDto(updatedTache);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, tacheDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTacheToMatchAllProperties(updatedTache);
    }

    @Test
    void putNonExistingTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, tacheDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.save(tache).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tache using partial update
        Tache partialUpdatedTache = new Tache();
        partialUpdatedTache.setId(tache.getId());

        partialUpdatedTache.nbHeuresEstimees(UPDATED_NB_HEURES_ESTIMEES).developpeurId(UPDATED_DEVELOPPEUR_ID);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedTache.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedTache))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Tache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTacheUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTache, tache), getPersistedTache(tache));
    }

    @Test
    void fullUpdateTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.save(tache).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tache using partial update
        Tache partialUpdatedTache = new Tache();
        partialUpdatedTache.setId(tache.getId());

        partialUpdatedTache
            .intitule(UPDATED_INTITULE)
            .dateCreation(UPDATED_DATE_CREATION)
            .nbHeuresEstimees(UPDATED_NB_HEURES_ESTIMEES)
            .nbHeuresReelles(UPDATED_NB_HEURES_REELLES)
            .developpeurId(UPDATED_DEVELOPPEUR_ID)
            .projetId(UPDATED_PROJET_ID);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedTache.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedTache))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Tache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTacheUpdatableFieldsEquals(partialUpdatedTache, getPersistedTache(partialUpdatedTache));
    }

    @Test
    void patchNonExistingTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, tacheDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(tacheDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteTache() {
        // Initialize the database
        insertedTache = tacheRepository.save(tache).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tache
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, tache.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    @Test
    void partialUpdateTachePersistsRelationForeignKeys() throws Exception {
        // Initialize the database with a tache that has no relation yet
        insertedTache = tacheRepository.save(tache).block();
        TypeTache typeTache = typeTacheRepository.save(new TypeTache().nom("Bug").couleur("#ff0000")).block();
        Colonne colonne = colonneRepository.save(new Colonne().nom("En cours")).block();

        try {
            TacheDTO patch = new TacheDTO();
            patch.setId(insertedTache.getId());
            TypeTacheDTO typeTacheDTO = new TypeTacheDTO();
            typeTacheDTO.setId(typeTache.getId());
            patch.setTypeTache(typeTacheDTO);
            ColonneDTO colonneDTO = new ColonneDTO();
            colonneDTO.setId(colonne.getId());
            patch.setColonne(colonneDTO);

            webTestClient
                .patch()
                .uri(ENTITY_API_URL_ID, insertedTache.getId())
                .contentType(MediaType.valueOf("application/merge-patch+json"))
                .bodyValue(om.writeValueAsBytes(patch))
                .exchange()
                .expectStatus()
                .isOk();

            // The response body echoes the mutated in-memory object, so only the persisted row proves anything:
            // typeTache and colonne are @Transient, and partialUpdate used to leave the foreign keys untouched.
            Tache persisted = getPersistedTache(insertedTache);
            assertThat(persisted.getTypeTacheId()).isEqualTo(typeTache.getId());
            assertThat(persisted.getColonneId()).isEqualTo(colonne.getId());
        } finally {
            tacheRepository.delete(insertedTache).block();
            insertedTache = null;
            colonneRepository.delete(colonne).block();
            typeTacheRepository.delete(typeTache).block();
        }
    }

    protected long getRepositoryCount() {
        return tacheRepository.count().block();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Tache getPersistedTache(Tache tache) {
        return tacheRepository.findById(tache.getId()).block();
    }

    protected void assertPersistedTacheToMatchAllProperties(Tache expectedTache) {
        // Test fails because reactive api returns an empty object instead of null
        // assertTacheAllPropertiesEquals(expectedTache, getPersistedTache(expectedTache));
        assertTacheUpdatableFieldsEquals(expectedTache, getPersistedTache(expectedTache));
    }

    protected void assertPersistedTacheToMatchUpdatableProperties(Tache expectedTache) {
        // Test fails because reactive api returns an empty object instead of null
        // assertTacheAllUpdatablePropertiesEquals(expectedTache, getPersistedTache(expectedTache));
        assertTacheUpdatableFieldsEquals(expectedTache, getPersistedTache(expectedTache));
    }
}
