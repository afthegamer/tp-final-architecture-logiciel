package fr.esgi.kanban.app.web.rest;

import static fr.esgi.kanban.app.domain.TypeTacheAsserts.*;
import static fr.esgi.kanban.app.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.app.IntegrationTest;
import fr.esgi.kanban.app.domain.TypeTache;
import fr.esgi.kanban.app.repository.EntityManager;
import fr.esgi.kanban.app.repository.TypeTacheRepository;
import fr.esgi.kanban.app.security.AuthoritiesConstants;
import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
import fr.esgi.kanban.app.service.mapper.TypeTacheMapper;
import java.time.Duration;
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
 * Integration tests for the {@link TypeTacheResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser(authorities = AuthoritiesConstants.ADMIN)
class TypeTacheResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_COULEUR = "AAAAAAAAAA";
    private static final String UPDATED_COULEUR = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/type-taches";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private TypeTacheRepository typeTacheRepository;

    @Autowired
    private TypeTacheMapper typeTacheMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private TypeTache typeTache;

    private TypeTache insertedTypeTache;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TypeTache createEntity() {
        return new TypeTache().nom(DEFAULT_NOM).couleur(DEFAULT_COULEUR);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static TypeTache createUpdatedEntity() {
        return new TypeTache().nom(UPDATED_NOM).couleur(UPDATED_COULEUR);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(TypeTache.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        typeTache = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTypeTache != null) {
            typeTacheRepository.delete(insertedTypeTache).block();
            insertedTypeTache = null;
        }
        deleteEntities(em);
    }

    @Test
    void createTypeTache() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);
        var returnedTypeTacheDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(TypeTacheDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the TypeTache in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTypeTache = typeTacheMapper.toEntity(returnedTypeTacheDTO);
        assertTypeTacheUpdatableFieldsEquals(returnedTypeTache, getPersistedTypeTache(returnedTypeTache));

        insertedTypeTache = returnedTypeTache;
    }

    @Test
    void createTypeTacheWithExistingId() throws Exception {
        // Create the TypeTache with an existing ID
        typeTache.setId(1L);
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        typeTache.setNom(null);

        // Create the TypeTache, which fails.
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkCouleurIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        typeTache.setCouleur(null);

        // Create the TypeTache, which fails.
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllTypeTachesAsStream() {
        // Initialize the database
        typeTacheRepository.save(typeTache).block();

        List<TypeTache> typeTacheList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(TypeTacheDTO.class)
            .getResponseBody()
            .map(typeTacheMapper::toEntity)
            .filter(typeTache::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(typeTacheList).isNotNull();
        assertThat(typeTacheList).hasSize(1);
        TypeTache testTypeTache = typeTacheList.get(0);

        // Test fails because reactive api returns an empty object instead of null
        // assertTypeTacheAllPropertiesEquals(typeTache, testTypeTache);
        assertTypeTacheUpdatableFieldsEquals(typeTache, testTypeTache);
    }

    @Test
    void getAllTypeTaches() {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.save(typeTache).block();

        // Get all the typeTacheList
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
            .value(hasItem(typeTache.getId().intValue()))
            .jsonPath("$.[*].nom")
            .value(hasItem(DEFAULT_NOM))
            .jsonPath("$.[*].couleur")
            .value(hasItem(DEFAULT_COULEUR));
    }

    @Test
    void getTypeTache() {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.save(typeTache).block();

        // Get the typeTache
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, typeTache.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(typeTache.getId().intValue()))
            .jsonPath("$.nom")
            .value(is(DEFAULT_NOM))
            .jsonPath("$.couleur")
            .value(is(DEFAULT_COULEUR));
    }

    @Test
    void getNonExistingTypeTache() {
        // Get the typeTache
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingTypeTache() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.save(typeTache).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the typeTache
        TypeTache updatedTypeTache = typeTacheRepository.findById(typeTache.getId()).block();
        updatedTypeTache.nom(UPDATED_NOM).couleur(UPDATED_COULEUR);
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(updatedTypeTache);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, typeTacheDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTypeTacheToMatchAllProperties(updatedTypeTache);
    }

    @Test
    void putNonExistingTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, typeTacheDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateTypeTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.save(typeTache).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the typeTache using partial update
        TypeTache partialUpdatedTypeTache = new TypeTache();
        partialUpdatedTypeTache.setId(typeTache.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedTypeTache.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedTypeTache))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the TypeTache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTypeTacheUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTypeTache, typeTache),
            getPersistedTypeTache(typeTache)
        );
    }

    @Test
    void fullUpdateTypeTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.save(typeTache).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the typeTache using partial update
        TypeTache partialUpdatedTypeTache = new TypeTache();
        partialUpdatedTypeTache.setId(typeTache.getId());

        partialUpdatedTypeTache.nom(UPDATED_NOM).couleur(UPDATED_COULEUR);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedTypeTache.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedTypeTache))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the TypeTache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTypeTacheUpdatableFieldsEquals(partialUpdatedTypeTache, getPersistedTypeTache(partialUpdatedTypeTache));
    }

    @Test
    void patchNonExistingTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, typeTacheDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(typeTacheDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteTypeTache() {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.save(typeTache).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the typeTache
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, typeTache.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return typeTacheRepository.count().block();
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

    protected TypeTache getPersistedTypeTache(TypeTache typeTache) {
        return typeTacheRepository.findById(typeTache.getId()).block();
    }

    protected void assertPersistedTypeTacheToMatchAllProperties(TypeTache expectedTypeTache) {
        // Test fails because reactive api returns an empty object instead of null
        // assertTypeTacheAllPropertiesEquals(expectedTypeTache, getPersistedTypeTache(expectedTypeTache));
        assertTypeTacheUpdatableFieldsEquals(expectedTypeTache, getPersistedTypeTache(expectedTypeTache));
    }

    protected void assertPersistedTypeTacheToMatchUpdatableProperties(TypeTache expectedTypeTache) {
        // Test fails because reactive api returns an empty object instead of null
        // assertTypeTacheAllUpdatablePropertiesEquals(expectedTypeTache, getPersistedTypeTache(expectedTypeTache));
        assertTypeTacheUpdatableFieldsEquals(expectedTypeTache, getPersistedTypeTache(expectedTypeTache));
    }
}
