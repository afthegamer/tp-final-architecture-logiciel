package fr.esgi.kanban.app.web.rest;

import static fr.esgi.kanban.app.domain.ProjetAsserts.*;
import static fr.esgi.kanban.app.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.app.IntegrationTest;
import fr.esgi.kanban.app.domain.Projet;
import fr.esgi.kanban.app.repository.EntityManager;
import fr.esgi.kanban.app.repository.ProjetRepository;
import fr.esgi.kanban.app.security.AuthoritiesConstants;
import fr.esgi.kanban.app.service.dto.ProjetDTO;
import fr.esgi.kanban.app.service.mapper.ProjetMapper;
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
 * Integration tests for the {@link ProjetResource} REST controller.
 */
@IntegrationTest
@AutoConfigureWebTestClient(timeout = IntegrationTest.DEFAULT_ENTITY_TIMEOUT)
@WithMockUser(authorities = AuthoritiesConstants.ADMIN)
class ProjetResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "WI-525";
    private static final String UPDATED_CODE = "NP-311";

    private static final LocalDate DEFAULT_DATE_HEURE_CREATION = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_HEURE_CREATION = LocalDate.now(ZoneId.systemDefault());

    private static final LocalDate DEFAULT_DATE_HEURE_LIVRAISON = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_DATE_HEURE_LIVRAISON = LocalDate.now(ZoneId.systemDefault());

    private static final String ENTITY_API_URL = "/api/projets";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2L * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ProjetRepository projetRepository;

    @Autowired
    private ProjetMapper projetMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private WebTestClient webTestClient;

    private Projet projet;

    private Projet insertedProjet;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Projet createEntity() {
        return new Projet()
            .nom(DEFAULT_NOM)
            .code(DEFAULT_CODE)
            .dateHeureCreation(DEFAULT_DATE_HEURE_CREATION)
            .dateHeureLivraison(DEFAULT_DATE_HEURE_LIVRAISON);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Projet createUpdatedEntity() {
        return new Projet()
            .nom(UPDATED_NOM)
            .code(UPDATED_CODE)
            .dateHeureCreation(UPDATED_DATE_HEURE_CREATION)
            .dateHeureLivraison(UPDATED_DATE_HEURE_LIVRAISON);
    }

    public static void deleteEntities(EntityManager em) {
        try {
            em.deleteAll(Projet.class).block();
        } catch (Exception e) {
            // It can fail, if other entities are still referring this - it will be removed later.
        }
    }

    @BeforeEach
    void initTest() {
        projet = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedProjet != null) {
            projetRepository.delete(insertedProjet).block();
            insertedProjet = null;
        }
        deleteEntities(em);
    }

    @Test
    void createProjet() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);
        var returnedProjetDTO = webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isCreated()
            .expectBody(ProjetDTO.class)
            .returnResult()
            .getResponseBody();

        // Validate the Projet in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedProjet = projetMapper.toEntity(returnedProjetDTO);
        assertProjetUpdatableFieldsEquals(returnedProjet, getPersistedProjet(returnedProjet));

        insertedProjet = returnedProjet;
    }

    @Test
    void createProjetWithExistingId() throws Exception {
        // Create the Projet with an existing ID
        projet.setId(1L);
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setNom(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setCode(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkDateHeureCreationIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setDateHeureCreation(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void checkDateHeureLivraisonIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setDateHeureLivraison(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        webTestClient
            .post()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    void getAllProjetsAsStream() {
        // Initialize the database
        projetRepository.save(projet).block();

        List<Projet> projetList = webTestClient
            .get()
            .uri(ENTITY_API_URL)
            .accept(MediaType.APPLICATION_NDJSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentTypeCompatibleWith(MediaType.APPLICATION_NDJSON)
            .returnResult(ProjetDTO.class)
            .getResponseBody()
            .map(projetMapper::toEntity)
            .filter(projet::equals)
            .collectList()
            .block(Duration.ofSeconds(5));

        assertThat(projetList).isNotNull();
        assertThat(projetList).hasSize(1);
        Projet testProjet = projetList.get(0);

        // Test fails because reactive api returns an empty object instead of null
        // assertProjetAllPropertiesEquals(projet, testProjet);
        assertProjetUpdatableFieldsEquals(projet, testProjet);
    }

    @Test
    void getAllProjets() {
        // Initialize the database
        insertedProjet = projetRepository.save(projet).block();

        // Get all the projetList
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
            .value(hasItem(projet.getId().intValue()))
            .jsonPath("$.[*].nom")
            .value(hasItem(DEFAULT_NOM))
            .jsonPath("$.[*].code")
            .value(hasItem(DEFAULT_CODE))
            .jsonPath("$.[*].dateHeureCreation")
            .value(hasItem(DEFAULT_DATE_HEURE_CREATION.toString()))
            .jsonPath("$.[*].dateHeureLivraison")
            .value(hasItem(DEFAULT_DATE_HEURE_LIVRAISON.toString()));
    }

    @Test
    void getProjet() {
        // Initialize the database
        insertedProjet = projetRepository.save(projet).block();

        // Get the projet
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, projet.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isOk()
            .expectHeader()
            .contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id")
            .value(is(projet.getId().intValue()))
            .jsonPath("$.nom")
            .value(is(DEFAULT_NOM))
            .jsonPath("$.code")
            .value(is(DEFAULT_CODE))
            .jsonPath("$.dateHeureCreation")
            .value(is(DEFAULT_DATE_HEURE_CREATION.toString()))
            .jsonPath("$.dateHeureLivraison")
            .value(is(DEFAULT_DATE_HEURE_LIVRAISON.toString()));
    }

    @Test
    void getNonExistingProjet() {
        // Get the projet
        webTestClient
            .get()
            .uri(ENTITY_API_URL_ID, Long.MAX_VALUE)
            .accept(MediaType.APPLICATION_PROBLEM_JSON)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void putExistingProjet() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.save(projet).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the projet
        Projet updatedProjet = projetRepository.findById(projet.getId()).block();
        updatedProjet
            .nom(UPDATED_NOM)
            .code(UPDATED_CODE)
            .dateHeureCreation(UPDATED_DATE_HEURE_CREATION)
            .dateHeureLivraison(UPDATED_DATE_HEURE_LIVRAISON);
        ProjetDTO projetDTO = projetMapper.toDto(updatedProjet);

        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, projetDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProjetToMatchAllProperties(updatedProjet);
    }

    @Test
    void putNonExistingProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, projetDTO.getId())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithIdMismatchProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void putWithMissingIdPathParamProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .put()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void partialUpdateProjetWithPatch() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.save(projet).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the projet using partial update
        Projet partialUpdatedProjet = new Projet();
        partialUpdatedProjet.setId(projet.getId());

        partialUpdatedProjet
            .code(UPDATED_CODE)
            .dateHeureCreation(UPDATED_DATE_HEURE_CREATION)
            .dateHeureLivraison(UPDATED_DATE_HEURE_LIVRAISON);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedProjet.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedProjet))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Projet in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProjetUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedProjet, projet), getPersistedProjet(projet));
    }

    @Test
    void fullUpdateProjetWithPatch() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.save(projet).block();

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the projet using partial update
        Projet partialUpdatedProjet = new Projet();
        partialUpdatedProjet.setId(projet.getId());

        partialUpdatedProjet
            .nom(UPDATED_NOM)
            .code(UPDATED_CODE)
            .dateHeureCreation(UPDATED_DATE_HEURE_CREATION)
            .dateHeureLivraison(UPDATED_DATE_HEURE_LIVRAISON);

        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, partialUpdatedProjet.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(partialUpdatedProjet))
            .exchange()
            .expectStatus()
            .isOk();

        // Validate the Projet in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProjetUpdatableFieldsEquals(partialUpdatedProjet, getPersistedProjet(partialUpdatedProjet));
    }

    @Test
    void patchNonExistingProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, projetDTO.getId())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithIdMismatchProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL_ID, longCount.incrementAndGet())
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isBadRequest();

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void patchWithMissingIdPathParamProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        webTestClient
            .patch()
            .uri(ENTITY_API_URL)
            .contentType(MediaType.valueOf("application/merge-patch+json"))
            .bodyValue(om.writeValueAsBytes(projetDTO))
            .exchange()
            .expectStatus()
            .isEqualTo(405);

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    void deleteProjet() {
        // Initialize the database
        insertedProjet = projetRepository.save(projet).block();

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the projet
        webTestClient
            .delete()
            .uri(ENTITY_API_URL_ID, projet.getId())
            .accept(MediaType.APPLICATION_JSON)
            .exchange()
            .expectStatus()
            .isNoContent();

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return projetRepository.count().block();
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

    protected Projet getPersistedProjet(Projet projet) {
        return projetRepository.findById(projet.getId()).block();
    }

    protected void assertPersistedProjetToMatchAllProperties(Projet expectedProjet) {
        // Test fails because reactive api returns an empty object instead of null
        // assertProjetAllPropertiesEquals(expectedProjet, getPersistedProjet(expectedProjet));
        assertProjetUpdatableFieldsEquals(expectedProjet, getPersistedProjet(expectedProjet));
    }

    protected void assertPersistedProjetToMatchUpdatableProperties(Projet expectedProjet) {
        // Test fails because reactive api returns an empty object instead of null
        // assertProjetAllUpdatablePropertiesEquals(expectedProjet, getPersistedProjet(expectedProjet));
        assertProjetUpdatableFieldsEquals(expectedProjet, getPersistedProjet(expectedProjet));
    }
}
