package fr.esgi.kanban.app.web.rest;

import static fr.esgi.kanban.app.domain.ColonneAsserts.*;
import static fr.esgi.kanban.app.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.app.IntegrationTest;
import fr.esgi.kanban.app.domain.Colonne;
import fr.esgi.kanban.app.repository.ColonneRepository;
import fr.esgi.kanban.app.repository.EntityManager;
import fr.esgi.kanban.app.security.AuthoritiesConstants;
import fr.esgi.kanban.app.service.dto.ColonneDTO;
import fr.esgi.kanban.app.service.mapper.ColonneMapper;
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
 * Integration tests for the {@link ColonneResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser(authorities = AuthoritiesConstants.ADMIN)
class ColonneResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/colonnes";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ColonneRepository colonneRepository;

    @Autowired
    private ColonneMapper colonneMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Colonne colonne;

    private Colonne insertedColonne;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Colonne createEntity() {
        return new Colonne().nom(DEFAULT_NOM);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Colonne createUpdatedEntity() {
        return new Colonne().nom(UPDATED_NOM);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Colonne.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        colonne = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedColonne != null) {
            colonneRepository.delete(insertedColonne).block();
            insertedColonne = null;
        }
        deleteEntities(em);
    }

    @Test
    void createColonne() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);
        var returnedColonneDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ColonneDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Colonne in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedColonne = colonneMapper.toEntity(returnedColonneDTO);
        assertColonneUpdatableFieldsEquals(returnedColonne, getPersistedColonne(returnedColonne));

        insertedColonne = returnedColonne;
    }

    @Test
    void createColonneWithExistingId() throws Exception {
        // Create the Colonne with an existing ID
        colonne.setId(1L);
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        colonne.setNom(null);

        // Create the Colonne, which fails.
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllColonnesAsStream() {
        // Initialize the database
        colonneRepository.save(colonne).block();

        List<Colonne> colonneList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(ColonneDTO.class)
            .getResponseBody()
            .map(colonneMapper::toEntity)
            .filter(colonne::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(colonneList).isNotNull();
        assertThat(colonneList).hasSize(1);
        Colonne testColonne = colonneList.get(0);

        // Test fails because reactive api returns an empty object instead of null
        // assertColonneAllPropertiesEquals(colonne, testColonne);
        assertColonneUpdatableFieldsEquals(colonne, testColonne);
    }

    @Test
    void getAllColonnes() {
        // Initialize the database
        insertedColonne = colonneRepository.save(colonne).block();

        // Get all the colonneList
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
            .value(hasItem(colonne.getId().intValue()))
            .jsonPath("$.[*].nom")
            .value(hasItem(DEFAULT_NOM));
    }

    @Test
    void getColonne() {
        // Initialize the database
        insertedColonne = colonneRepository.save(colonne).block();

        // Get the colonne
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, colonne.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(colonne.getId().intValue()))
            .jsonPath("$.nom")
            .value(is(DEFAULT_NOM));
    }

    @Test
    void getNonExistingColonne() {
        // Get the colonne
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingColonne() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.save(colonne).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the colonne
        Colonne updatedColonne = colonneRepository.findById(colonne.getId()).block();
        updatedColonne.nom(UPDATED_NOM);
        ColonneDTO colonneDTO = colonneMapper.toDto(updatedColonne);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, colonneDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedColonneToMatchAllProperties(updatedColonne);
    }

    @Test
    void putNonExistingColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, colonneDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateColonneWithPatch() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.save(colonne).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the colonne using partial update
        Colonne partialUpdatedColonne = new Colonne();
        partialUpdatedColonne.setId(colonne.getId());

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedColonne.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedColonne))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Colonne in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertColonneUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedColonne, colonne), getPersistedColonne(colonne));
    }

    @Test
    void fullUpdateColonneWithPatch() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.save(colonne).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the colonne using partial update
        Colonne partialUpdatedColonne = new Colonne();
        partialUpdatedColonne.setId(colonne.getId());

        partialUpdatedColonne.nom(UPDATED_NOM);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedColonne.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedColonne))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Colonne in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertColonneUpdatableFieldsEquals(partialUpdatedColonne, getPersistedColonne(partialUpdatedColonne));
    }

    @Test
    void patchNonExistingColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, colonneDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(colonneDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteColonne() {
        // Initialize the database
        insertedColonne = colonneRepository.save(colonne).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the colonne
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, colonne.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return colonneRepository.count().block();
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

    protected Colonne getPersistedColonne(Colonne colonne) {
        return colonneRepository.findById(colonne.getId()).block();
    }

    protected void assertPersistedColonneToMatchAllProperties(Colonne expectedColonne) {
        // Test fails because reactive api returns an empty object instead of null
        // assertColonneAllPropertiesEquals(expectedColonne, getPersistedColonne(expectedColonne));
        assertColonneUpdatableFieldsEquals(expectedColonne, getPersistedColonne(expectedColonne));
    }

    protected void assertPersistedColonneToMatchUpdatableProperties(Colonne expectedColonne) {
        // Test fails because reactive api returns an empty object instead of null
        // assertColonneAllUpdatablePropertiesEquals(expectedColonne, getPersistedColonne(expectedColonne));
        assertColonneUpdatableFieldsEquals(expectedColonne, getPersistedColonne(expectedColonne));
    }
}
