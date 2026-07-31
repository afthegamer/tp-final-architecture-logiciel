package fr.esgi.kanban.developpeur.web.rest;

import static fr.esgi.kanban.developpeur.domain.DeveloppeurAsserts.*;
import static fr.esgi.kanban.developpeur.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.developpeur.IntegrationTest;
import fr.esgi.kanban.developpeur.security.AuthoritiesConstants;
import fr.esgi.kanban.developpeur.domain.Developpeur;
import fr.esgi.kanban.developpeur.repository.DeveloppeurRepository;
import fr.esgi.kanban.developpeur.service.dto.DeveloppeurDTO;
import fr.esgi.kanban.developpeur.service.mapper.DeveloppeurMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link DeveloppeurResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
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
    private MockMvc restDeveloppeurMockMvc;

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

    @BeforeEach
    void initTest() {
        developpeur = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedDeveloppeur != null) {
            developpeurRepository.delete(insertedDeveloppeur);
            insertedDeveloppeur = null;
        }
    }

    @Test
    @Transactional
    void createDeveloppeur() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);
        var returnedDeveloppeurDTO = om.readValue(
            restDeveloppeurMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(developpeurDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            DeveloppeurDTO.class
        );

        // Validate the Developpeur in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedDeveloppeur = developpeurMapper.toEntity(returnedDeveloppeurDTO);
        assertDeveloppeurUpdatableFieldsEquals(returnedDeveloppeur, getPersistedDeveloppeur(returnedDeveloppeur));

        insertedDeveloppeur = returnedDeveloppeur;
    }

    @Test
    @Transactional
    void createDeveloppeurWithExistingId() throws Exception {
        // Create the Developpeur with an existing ID
        developpeur.setId(1L);
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restDeveloppeurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(developpeurDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkPrenomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        developpeur.setPrenom(null);

        // Create the Developpeur, which fails.
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        restDeveloppeurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(developpeurDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        developpeur.setNom(null);

        // Create the Developpeur, which fails.
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        restDeveloppeurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(developpeurDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkEmailIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        developpeur.setEmail(null);

        // Create the Developpeur, which fails.
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        restDeveloppeurMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(developpeurDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllDeveloppeurs() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.saveAndFlush(developpeur);

        // Get all the developpeurList
        restDeveloppeurMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(developpeur.getId().intValue())))
            .andExpect(jsonPath("$.[*].prenom").value(hasItem(DEFAULT_PRENOM)))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].email").value(hasItem(DEFAULT_EMAIL)));
    }

    @Test
    @Transactional
    void getDeveloppeur() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.saveAndFlush(developpeur);

        // Get the developpeur
        restDeveloppeurMockMvc
            .perform(get(ENTITY_API_URL_ID, developpeur.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(developpeur.getId().intValue()))
            .andExpect(jsonPath("$.prenom").value(DEFAULT_PRENOM))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.email").value(DEFAULT_EMAIL));
    }

    @Test
    @Transactional
    void getNonExistingDeveloppeur() throws Exception {
        // Get the developpeur
        restDeveloppeurMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingDeveloppeur() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.saveAndFlush(developpeur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the developpeur
        Developpeur updatedDeveloppeur = developpeurRepository.findById(developpeur.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedDeveloppeur are not directly saved in db
        em.detach(updatedDeveloppeur);
        updatedDeveloppeur.prenom(UPDATED_PRENOM).nom(UPDATED_NOM).email(UPDATED_EMAIL);
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(updatedDeveloppeur);

        restDeveloppeurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, developpeurDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(developpeurDTO))
            )
            .andExpect(status().isOk());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedDeveloppeurToMatchAllProperties(updatedDeveloppeur);
    }

    @Test
    @Transactional
    void putNonExistingDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDeveloppeurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, developpeurDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(developpeurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeveloppeurMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(developpeurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeveloppeurMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(developpeurDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateDeveloppeurWithPatch() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.saveAndFlush(developpeur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the developpeur using partial update
        Developpeur partialUpdatedDeveloppeur = new Developpeur();
        partialUpdatedDeveloppeur.setId(developpeur.getId());

        partialUpdatedDeveloppeur.nom(UPDATED_NOM);

        restDeveloppeurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDeveloppeur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDeveloppeur))
            )
            .andExpect(status().isOk());

        // Validate the Developpeur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDeveloppeurUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedDeveloppeur, developpeur),
            getPersistedDeveloppeur(developpeur)
        );
    }

    @Test
    @Transactional
    void fullUpdateDeveloppeurWithPatch() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.saveAndFlush(developpeur);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the developpeur using partial update
        Developpeur partialUpdatedDeveloppeur = new Developpeur();
        partialUpdatedDeveloppeur.setId(developpeur.getId());

        partialUpdatedDeveloppeur.prenom(UPDATED_PRENOM).nom(UPDATED_NOM).email(UPDATED_EMAIL);

        restDeveloppeurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedDeveloppeur.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedDeveloppeur))
            )
            .andExpect(status().isOk());

        // Validate the Developpeur in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertDeveloppeurUpdatableFieldsEquals(partialUpdatedDeveloppeur, getPersistedDeveloppeur(partialUpdatedDeveloppeur));
    }

    @Test
    @Transactional
    void patchNonExistingDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restDeveloppeurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, developpeurDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(developpeurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeveloppeurMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(developpeurDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamDeveloppeur() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        developpeur.setId(longCount.incrementAndGet());

        // Create the Developpeur
        DeveloppeurDTO developpeurDTO = developpeurMapper.toDto(developpeur);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restDeveloppeurMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(developpeurDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Developpeur in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteDeveloppeur() throws Exception {
        // Initialize the database
        insertedDeveloppeur = developpeurRepository.saveAndFlush(developpeur);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the developpeur
        restDeveloppeurMockMvc
            .perform(delete(ENTITY_API_URL_ID, developpeur.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return developpeurRepository.count();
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
        return developpeurRepository.findById(developpeur.getId()).orElseThrow();
    }

    protected void assertPersistedDeveloppeurToMatchAllProperties(Developpeur expectedDeveloppeur) {
        assertDeveloppeurAllPropertiesEquals(expectedDeveloppeur, getPersistedDeveloppeur(expectedDeveloppeur));
    }

    protected void assertPersistedDeveloppeurToMatchUpdatableProperties(Developpeur expectedDeveloppeur) {
        assertDeveloppeurAllUpdatablePropertiesEquals(expectedDeveloppeur, getPersistedDeveloppeur(expectedDeveloppeur));
    }
}
