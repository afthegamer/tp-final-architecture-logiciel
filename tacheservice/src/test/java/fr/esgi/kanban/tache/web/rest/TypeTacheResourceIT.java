package fr.esgi.kanban.tache.web.rest;

import static fr.esgi.kanban.tache.domain.TypeTacheAsserts.*;
import static fr.esgi.kanban.tache.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import fr.esgi.kanban.tache.IntegrationTest;
import fr.esgi.kanban.tache.security.AuthoritiesConstants;
import fr.esgi.kanban.tache.domain.TypeTache;
import fr.esgi.kanban.tache.repository.TypeTacheRepository;
import fr.esgi.kanban.tache.service.dto.TypeTacheDTO;
import fr.esgi.kanban.tache.service.mapper.TypeTacheMapper;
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
 * Integration tests for the {@link TypeTacheResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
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
    private MockMvc restTypeTacheMockMvc;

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

    @BeforeEach
    void initTest() {
        typeTache = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTypeTache != null) {
            typeTacheRepository.delete(insertedTypeTache);
            insertedTypeTache = null;
        }
    }

    @Test
    @Transactional
    void createTypeTache() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);
        var returnedTypeTacheDTO = om.readValue(
            restTypeTacheMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(typeTacheDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TypeTacheDTO.class
        );

        // Validate the TypeTache in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTypeTache = typeTacheMapper.toEntity(returnedTypeTacheDTO);
        assertTypeTacheUpdatableFieldsEquals(returnedTypeTache, getPersistedTypeTache(returnedTypeTache));

        insertedTypeTache = returnedTypeTache;
    }

    @Test
    @Transactional
    void createTypeTacheWithExistingId() throws Exception {
        // Create the TypeTache with an existing ID
        typeTache.setId(1L);
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTypeTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(typeTacheDTO)))
            .andExpect(status().isBadRequest());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNomIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        typeTache.setNom(null);

        // Create the TypeTache, which fails.
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        restTypeTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(typeTacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCouleurIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        typeTache.setCouleur(null);

        // Create the TypeTache, which fails.
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        restTypeTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(typeTacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTypeTaches() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.saveAndFlush(typeTache);

        // Get all the typeTacheList
        restTypeTacheMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(typeTache.getId().intValue())))
            .andExpect(jsonPath("$.[*].nom").value(hasItem(DEFAULT_NOM)))
            .andExpect(jsonPath("$.[*].couleur").value(hasItem(DEFAULT_COULEUR)));
    }

    @Test
    @Transactional
    void getTypeTache() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.saveAndFlush(typeTache);

        // Get the typeTache
        restTypeTacheMockMvc
            .perform(get(ENTITY_API_URL_ID, typeTache.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(typeTache.getId().intValue()))
            .andExpect(jsonPath("$.nom").value(DEFAULT_NOM))
            .andExpect(jsonPath("$.couleur").value(DEFAULT_COULEUR));
    }

    @Test
    @Transactional
    void getNonExistingTypeTache() throws Exception {
        // Get the typeTache
        restTypeTacheMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTypeTache() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.saveAndFlush(typeTache);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the typeTache
        TypeTache updatedTypeTache = typeTacheRepository.findById(typeTache.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTypeTache are not directly saved in db
        em.detach(updatedTypeTache);
        updatedTypeTache.nom(UPDATED_NOM).couleur(UPDATED_COULEUR);
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(updatedTypeTache);

        restTypeTacheMockMvc
            .perform(
                put(ENTITY_API_URL_ID, typeTacheDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(typeTacheDTO))
            )
            .andExpect(status().isOk());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTypeTacheToMatchAllProperties(updatedTypeTache);
    }

    @Test
    @Transactional
    void putNonExistingTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTypeTacheMockMvc
            .perform(
                put(ENTITY_API_URL_ID, typeTacheDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(typeTacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTypeTacheMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(typeTacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTypeTacheMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(typeTacheDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTypeTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.saveAndFlush(typeTache);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the typeTache using partial update
        TypeTache partialUpdatedTypeTache = new TypeTache();
        partialUpdatedTypeTache.setId(typeTache.getId());

        partialUpdatedTypeTache.nom(UPDATED_NOM);

        restTypeTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTypeTache.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTypeTache))
            )
            .andExpect(status().isOk());

        // Validate the TypeTache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTypeTacheUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedTypeTache, typeTache),
            getPersistedTypeTache(typeTache)
        );
    }

    @Test
    @Transactional
    void fullUpdateTypeTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.saveAndFlush(typeTache);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the typeTache using partial update
        TypeTache partialUpdatedTypeTache = new TypeTache();
        partialUpdatedTypeTache.setId(typeTache.getId());

        partialUpdatedTypeTache.nom(UPDATED_NOM).couleur(UPDATED_COULEUR);

        restTypeTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTypeTache.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTypeTache))
            )
            .andExpect(status().isOk());

        // Validate the TypeTache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTypeTacheUpdatableFieldsEquals(partialUpdatedTypeTache, getPersistedTypeTache(partialUpdatedTypeTache));
    }

    @Test
    @Transactional
    void patchNonExistingTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTypeTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, typeTacheDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(typeTacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTypeTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(typeTacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTypeTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        typeTache.setId(longCount.incrementAndGet());

        // Create the TypeTache
        TypeTacheDTO typeTacheDTO = typeTacheMapper.toDto(typeTache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTypeTacheMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(typeTacheDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the TypeTache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTypeTache() throws Exception {
        // Initialize the database
        insertedTypeTache = typeTacheRepository.saveAndFlush(typeTache);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the typeTache
        restTypeTacheMockMvc
            .perform(delete(ENTITY_API_URL_ID, typeTache.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return typeTacheRepository.count();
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
        return typeTacheRepository.findById(typeTache.getId()).orElseThrow();
    }

    protected void assertPersistedTypeTacheToMatchAllProperties(TypeTache expectedTypeTache) {
        assertTypeTacheAllPropertiesEquals(expectedTypeTache, getPersistedTypeTache(expectedTypeTache));
    }

    protected void assertPersistedTypeTacheToMatchUpdatableProperties(TypeTache expectedTypeTache) {
        assertTypeTacheAllUpdatablePropertiesEquals(expectedTypeTache, getPersistedTypeTache(expectedTypeTache));
    }
}
