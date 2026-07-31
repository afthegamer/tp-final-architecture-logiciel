package fr.esgi.kanban.projet.web.rest;

import static fr.esgi.kanban.projet.domain.ProjetAsserts.*;
import static fr.esgi.kanban.projet.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.projet.IntegrationTest;
import fr.esgi.kanban.projet.security.AuthoritiesConstants;
import fr.esgi.kanban.projet.domain.Projet;
import fr.esgi.kanban.projet.repository.ProjetRepository;
import fr.esgi.kanban.projet.service.dto.ProjetDTO;
import fr.esgi.kanban.projet.service.mapper.ProjetMapper;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ProjetResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser(authorities = AuthoritiesConstants.ADMIN)
class ProjetResourceIT {

    private static final String DEFAULT_NOM = "AAAAAAAAAA";
    private static final String UPDATED_NOM = "BBBBBBBBBB";

    private static final String DEFAULT_CODE = "TW-250";
    private static final String UPDATED_CODE = "TP-216";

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
    private MockMvc restProjetMockMvc;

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

    @BeforeEach
    void initTest() {
        projet = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedProjet != null) {
            projetRepository.delete(insertedProjet);
            insertedProjet = null;
        }
    }

    @Test
    @Transactional
    void createProjet() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);
        var returnedProjetDTO = om.readValue(
            restProjetMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ProjetDTO.class
        );

        // Validate the Projet in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedProjet = projetMapper.toEntity(returnedProjetDTO);
        assertProjetUpdatableFieldsEquals(returnedProjet, getPersistedProjet(returnedProjet));

        insertedProjet = returnedProjet;
    }

    @Test
    @Transactional
    void createProjetWithExistingId() throws Exception {
        // Create the Projet with an existing ID
        projet.setId(1L);
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restProjetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setNom(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        restProjetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setCode(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        restProjetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateHeureCreationIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setDateHeureCreation(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        restProjetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateHeureLivraisonIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        projet.setDateHeureLivraison(null);

        // Create the Projet, which fails.
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        restProjetMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllProjets() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.saveAndFlush(projet);

        // Get all the projetList
        restProjetMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(projet.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].code").value(hasItem(DEFAULT_CODE)))
            .andExpect(jsonPath("$.[*].dateHeureCreation").value(hasItem(DEFAULT_DATE_HEURE_CREATION.toString())))
            .andExpect(jsonPath("$.[*].dateHeureLivraison").value(hasItem(DEFAULT_DATE_HEURE_LIVRAISON.toString())));
    }

    @Test
    @Transactional
    void getProjet() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.saveAndFlush(projet);

        // Get the projet
        restProjetMockMvc
            .perform(get(ENTITY_API_URL_ID, projet.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(projet.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.code").value(DEFAULT_CODE))
            .andExpect(jsonPath("$.dateHeureCreation").value(DEFAULT_DATE_HEURE_CREATION.toString()))
            .andExpect(jsonPath("$.dateHeureLivraison").value(DEFAULT_DATE_HEURE_LIVRAISON.toString()));
    }

    @Test
    @Transactional
    void getNonExistingProjet() throws Exception {
        // Get the projet
        restProjetMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProjet() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.saveAndFlush(projet);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the projet
        Projet updatedProjet = projetRepository.findById(projet.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedProjet are not directly saved in db
        em.detach(updatedProjet);
        updatedProjet
            .nom(UPDATED_NOM)
            .code(UPDATED_CODE)
            .dateHeureCreation(UPDATED_DATE_HEURE_CREATION)
            .dateHeureLivraison(UPDATED_DATE_HEURE_LIVRAISON);
        ProjetDTO projetDTO = projetMapper.toDto(updatedProjet);

        restProjetMockMvc
            .perform(
                put(ENTITY_API_URL_ID, projetDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO))
            )
            .andExpect(status().isOk());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProjetToMatchAllProperties(updatedProjet);
    }

    @Test
    @Transactional
    void putNonExistingProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProjetMockMvc
            .perform(
                put(ENTITY_API_URL_ID, projetDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjetMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(projetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjetMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateProjetWithPatch() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.saveAndFlush(projet);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the projet using partial update
        Projet partialUpdatedProjet = new Projet();
        partialUpdatedProjet.setId(projet.getId());

        partialUpdatedProjet.nom(UPDATED_NOM);

        restProjetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProjet.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProjet))
            )
            .andExpect(status().isOk());

        // Validate the Projet in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProjetUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedProjet, projet), getPersistedProjet(projet));
    }

    @Test
    @Transactional
    void fullUpdateProjetWithPatch() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.saveAndFlush(projet);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the projet using partial update
        Projet partialUpdatedProjet = new Projet();
        partialUpdatedProjet.setId(projet.getId());

        partialUpdatedProjet
            .nom(UPDATED_NOM)
            .code(UPDATED_CODE)
            .dateHeureCreation(UPDATED_DATE_HEURE_CREATION)
            .dateHeureLivraison(UPDATED_DATE_HEURE_LIVRAISON);

        restProjetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProjet.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProjet))
            )
            .andExpect(status().isOk());

        // Validate the Projet in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProjetUpdatableFieldsEquals(partialUpdatedProjet, getPersistedProjet(partialUpdatedProjet));
    }

    @Test
    @Transactional
    void patchNonExistingProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProjetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, projetDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(projetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjetMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(projetDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProjet() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        projet.setId(longCount.incrementAndGet());

        // Create the Projet
        ProjetDTO projetDTO = projetMapper.toDto(projet);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProjetMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(projetDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Projet in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteProjet() throws Exception {
        // Initialize the database
        insertedProjet = projetRepository.saveAndFlush(projet);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the projet
        restProjetMockMvc
            .perform(delete(ENTITY_API_URL_ID, projet.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return projetRepository.count();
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
        return projetRepository.findById(projet.getId()).orElseThrow();
    }

    protected void assertPersistedProjetToMatchAllProperties(Projet expectedProjet) {
        assertProjetAllPropertiesEquals(expectedProjet, getPersistedProjet(expectedProjet));
    }

    protected void assertPersistedProjetToMatchUpdatableProperties(Projet expectedProjet) {
        assertProjetAllUpdatablePropertiesEquals(expectedProjet, getPersistedProjet(expectedProjet));
    }
}
