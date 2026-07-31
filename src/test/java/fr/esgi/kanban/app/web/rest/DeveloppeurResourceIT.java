package fr.esgi.kanban.app.web.rest;

import static fr.esgi.kanban.app.domain.DeveloppeurAsserts.*;
import static fr.esgi.kanban.app.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.app.IntegrationTest;
import fr.esgi.kanban.app.domain.Developpeur;
import fr.esgi.kanban.app.repository.DeveloppeurRepository;
import fr.esgi.kanban.app.repository.EntityManager;
import fr.esgi.kanban.app.security.AuthoritiesConstants;
import fr.esgi.kanban.app.service.dto.DeveloppeurDTO;
import fr.esgi.kanban.app.service.mapper.DeveloppeurMapper;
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
 * Integration tests for the {@link DeveloppeurResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser(authorities = AuthoritiesConstants.ADMIN)
class DeveloppeurResourceIT {

    private static final String DEFAULT_PRENOM = "AAAAAAAAAA";
    private static final String UPDATED_PRENOM = "BBBBBBBBBB";

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_EMAIL = "AAAAAAAAAA";
    private static final String UPDATED_EMAIL = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/developpeurs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private DeveloppeurRepository developpeurRepository;

    @Autowired
    private DeveloppeurMapper developpeurMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Developpeur developpeur;

    private Developpeur insertedDeveloppeur;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Developpeur createEntity() {
        return new Developpeur().prenom(DEFAULT_PRENOM).nom(DEFAULT_NOM).email(DEFAULT_EMAIL);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Developpeur createUpdatedEntity() {
        return new Developpeur().prenom(UPDATED_PRENOM).nom(UPDATED_NOM).email(UPDATED_EMAIL);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Developpeur.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        developpeur = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedDeveloppeur != null) {
            developpeurRepository.delete(insertedDeveloppeur).block();
            insertedDeveloppeur = null;
        }
        deleteEntities(em);
    }

    @Test
    void createDeveloppeur() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);
        var returnedDeveloppeurDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(DeveloppeurDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Developpeur in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDeveloppeur = developpeurMapper.toEntity(returnedDeveloppeurDTO);
        assertDeveloppeurUpdatableFieldsEquals(returnedDeveloppeur, getPersistedDeveloppeur(returnedDeveloppeur));

        insertedDeveloppeur = returnedDeveloppeur;
    }

    @Test
    void createDeveloppeurWithExistingId() throws Exception {
        // Create the Developpeur with an existing ID
        developpeur.setId(1L);
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkPrenomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        developpeur.setPrenom(null);

        // Create the Developpeur, which fails.
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        developpeur.setNom(null);

        // Create the Developpeur, which fails.
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        developpeur.setEmail(null);

        // Create the Developpeur, which fails.
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllDeveloppeursAsStream() {
        // Initialize the database
        developpeurRepository.save(developpeur).block();

        List<Developpeur> developpeurList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(DeveloppeurDTO.class)
            .getResponseBody()
            .map(developpeurMapper::toEntity)
            .filter(developpeur::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(developpeurList).isNotNull();
        assertThat(developpeurList).hasSize(1);
        Developpeur testDeveloppeur = developpeurList.get(0);

        // Test fails because reactive api returns an empty object instead of null
        // assertDeveloppeurAllPropertiesEquals(developpeur, testDeveloppeur);
        assertDeveloppeurUpdatableFieldsEquals(developpeur, testDeveloppeur);
    }

    @Test
    void getAllDeveloppeurs() {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.save(developpeur).block();

        // Get all the developpeurList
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
            .value(hasItem(developpeur.getId().intValue()))
            .jsonPath("$.[*].prenom")
            .value(hasItem(DEFAULT_PRENOM))
            .jsonPath("$.[*].nom")
            .value(hasItem(DEFAULT_NOM))
            .jsonPath("$.[*].email")
            .value(hasItem(DEFAULT_EMAIL));
    }

    @Test
    void getDeveloppeur() {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.save(developpeur).block();

        // Get the developpeur
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, developpeur.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(developpeur.getId().intValue()))
            .jsonPath("$.prenom")
            .value(is(DEFAULT_PRENOM))
            .jsonPath("$.nom")
            .value(is(DEFAULT_NOM))
            .jsonPath("$.email")
            .value(is(DEFAULT_EMAIL));
    }

    @Test
    void getNonExistingDeveloppeur() {
        // Get the developpeur
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingDeveloppeur() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.save(developpeur).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the developpeur
        Developpeur updatedDeveloppeur = developpeurRepository.findById(developpeur.getId()).block();
        updatedDeveloppeur.prenom(UPDATED_PRENOM).nom(UPDATED_NOM).email(UPDATED_EMAIL);
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(updatedDeveloppeur);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, developpeurDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDeveloppeurToMatchAllProperties(updatedDeveloppeur);
    }

    @Test
    void putNonExistingDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, developpeurDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateDeveloppeurWithPatch() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.save(developpeur).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the developpeur using partial update
        Developpeur partialUpdatedDeveloppeur = new Developpeur();
        partialUpdatedDeveloppeur.setId(developpeur.getId());

        partialUpdatedDeveloppeur.nom(UPDATED_NOM).email(UPDATED_EMAIL);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedDeveloppeur.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedDeveloppeur))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Developpeur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDeveloppeurUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDeveloppeur, developpeur),
            getPersistedDeveloppeur(developpeur)
        );
    }

    @Test
    void fullUpdateDeveloppeurWithPatch() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.save(developpeur).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the developpeur using partial update
        Developpeur partialUpdatedDeveloppeur = new Developpeur();
        partialUpdatedDeveloppeur.setId(developpeur.getId());

        partialUpdatedDeveloppeur.prenom(UPDATED_PRENOM).nom(UPDATED_NOM).email(UPDATED_EMAIL);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedDeveloppeur.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedDeveloppeur))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Developpeur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDeveloppeurUpdatableFieldsEquals(partialUpdatedDeveloppeur, getPersistedDeveloppeur(partialUpdatedDeveloppeur));
    }

    @Test
    void patchNonExistingDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, developpeurDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(developpeurDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteDeveloppeur() {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.save(developpeur).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the developpeur
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, developpeur.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return developpeurRepository.count().block();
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

    protected Developpeur getPersistedDeveloppeur(Developpeur developpeur) {
        return developpeurRepository.findById(developpeur.getId()).block();
    }

    protected void assertPersistedDeveloppeurToMatchAllProperties(Developpeur expectedDeveloppeur) {
        // Test fails because reactive api returns an empty object instead of null
        // assertDeveloppeurAllPropertiesEquals(expectedDeveloppeur, getPersistedDeveloppeur(expectedDeveloppeur));
        assertDeveloppeurUpdatableFieldsEquals(expectedDeveloppeur, getPersistedDeveloppeur(expectedDeveloppeur));
    }

    protected void assertPersistedDeveloppeurToMatchUpdatableProperties(Developpeur expectedDeveloppeur) {
        // Test fails because reactive api returns an empty object instead of null
        // assertDeveloppeurAllUpdatablePropertiesEquals(expectedDeveloppeur, getPersistedDeveloppeur(expectedDeveloppeur));
        assertDeveloppeurUpdatableFieldsEquals(expectedDeveloppeur, getPersistedDeveloppeur(expectedDeveloppeur));
    }
}
