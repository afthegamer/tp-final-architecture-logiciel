package fr.esgi.kanban.tache.web.rest;

import static fr.esgi.kanban.tache.domain.ColonneAsserts.*;
import static fr.esgi.kanban.tache.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.tache.IntegrationTest;
import fr.esgi.kanban.tache.security.AuthoritiesConstants;
import fr.esgi.kanban.tache.domain.Colonne;
import fr.esgi.kanban.tache.repository.ColonneRepository;
import fr.esgi.kanban.tache.service.dto.ColonneDTO;
import fr.esgi.kanban.tache.service.mapper.ColonneMapper;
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
 * Integration tests for the {@link ColonneResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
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
    private MockMvc restColonneMockMvc;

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

    @BeforeEach
    void initTest() {
        colonne = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedColonne != null) {
            colonneRepository.delete(insertedColonne);
            insertedColonne = null;
        }
    }

    @Test
    @Transactional
    void createColonne() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);
        var returnedColonneDTO = om.readValue(
            restColonneMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(colonneDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ColonneDTO.class
        );

        // Validate the Colonne in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedColonne = colonneMapper.toEntity(returnedColonneDTO);
        assertColonneUpdatableFieldsEquals(returnedColonne, getPersistedColonne(returnedColonne));

        insertedColonne = returnedColonne;
    }

    @Test
    @Transactional
    void createColonneWithExistingId() throws Exception {
        // Create the Colonne with an existing ID
        colonne.setId(1L);
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restColonneMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(colonneDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        colonne.setNom(null);

        // Create the Colonne, which fails.
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        restColonneMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(colonneDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllColonnes() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.saveAndFlush(colonne);

        // Get all the colonneList
        restColonneMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(colonne.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)));
    }

    @Test
    @Transactional
    void getColonne() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.saveAndFlush(colonne);

        // Get the colonne
        restColonneMockMvc
            .perform(get(ENTITY_API_URL_ID, colonne.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(colonne.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM));
    }

    @Test
    @Transactional
    void getNonExistingColonne() throws Exception {
        // Get the colonne
        restColonneMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingColonne() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.saveAndFlush(colonne);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the colonne
        Colonne updatedColonne = colonneRepository.findById(colonne.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedColonne are not directly saved in db
        em.detach(updatedColonne);
        updatedColonne.nom(UPDATED_NOM);
        ColonneDTO colonneDTO = colonneMapper.toDto(updatedColonne);

        restColonneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, colonneDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(colonneDTO))
            )
            .andExpect(status().isOk());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedColonneToMatchAllProperties(updatedColonne);
    }

    @Test
    @Transactional
    void putNonExistingColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restColonneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, colonneDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(colonneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restColonneMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(colonneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restColonneMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(colonneDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateColonneWithPatch() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.saveAndFlush(colonne);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the colonne using partial update
        Colonne partialUpdatedColonne = new Colonne();
        partialUpdatedColonne.setId(colonne.getId());

        restColonneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedColonne.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedColonne))
            )
            .andExpect(status().isOk());

        // Validate the Colonne in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertColonneUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedColonne, colonne), getPersistedColonne(colonne));
    }

    @Test
    @Transactional
    void fullUpdateColonneWithPatch() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.saveAndFlush(colonne);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the colonne using partial update
        Colonne partialUpdatedColonne = new Colonne();
        partialUpdatedColonne.setId(colonne.getId());

        partialUpdatedColonne.nom(UPDATED_NOM);

        restColonneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedColonne.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedColonne))
            )
            .andExpect(status().isOk());

        // Validate the Colonne in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertColonneUpdatableFieldsEquals(partialUpdatedColonne, getPersistedColonne(partialUpdatedColonne));
    }

    @Test
    @Transactional
    void patchNonExistingColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restColonneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, colonneDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(colonneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restColonneMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(colonneDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamColonne() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        colonne.setId(longCount.incrementAndGet());

        // Create the Colonne
        ColonneDTO colonneDTO = colonneMapper.toDto(colonne);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restColonneMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(colonneDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Colonne in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteColonne() throws Exception {
        // Initialize the database
        insertedColonne = colonneRepository.saveAndFlush(colonne);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the colonne
        restColonneMockMvc
            .perform(delete(ENTITY_API_URL_ID, colonne.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return colonneRepository.count();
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
        return colonneRepository.findById(colonne.getId()).orElseThrow();
    }

    protected void assertPersistedColonneToMatchAllProperties(Colonne expectedColonne) {
        assertColonneAllPropertiesEquals(expectedColonne, getPersistedColonne(expectedColonne));
    }

    protected void assertPersistedColonneToMatchUpdatableProperties(Colonne expectedColonne) {
        assertColonneAllUpdatablePropertiesEquals(expectedColonne, getPersistedColonne(expectedColonne));
    }
}
