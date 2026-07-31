package fr.esgi.kanban.tache.web.rest;

import static fr.esgi.kanban.tache.domain.TacheAsserts.*;
import static fr.esgi.kanban.tache.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import fr.esgi.kanban.tache.IntegrationTest;
import fr.esgi.kanban.tache.client.DeveloppeurClient;
import fr.esgi.kanban.tache.client.ProjetClient;
import fr.esgi.kanban.tache.domain.Tache;
import fr.esgi.kanban.tache.repository.TacheRepository;
import fr.esgi.kanban.tache.service.TacheService;
import fr.esgi.kanban.tache.service.dto.TacheDTO;
import fr.esgi.kanban.tache.service.mapper.TacheMapper;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link TacheResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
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

    @MockitoBean
    private DeveloppeurClient developpeurClient;

    @MockitoBean
    private ProjetClient projetClient;

    @Autowired
    private TacheRepository tacheRepository;

    @Mock
    private TacheRepository tacheRepositoryMock;

    @Autowired
    private TacheMapper tacheMapper;

    @Mock
    private TacheService tacheServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restTacheMockMvc;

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

    @BeforeEach
    void initTest() {
        tache = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedTache != null) {
            tacheRepository.delete(insertedTache);
            insertedTache = null;
        }
    }

    private static FeignException.NotFound notFound(String url) {
        Request request = Request.create(
            Request.HttpMethod.GET,
            url,
            java.util.Collections.emptyMap(),
            Request.Body.empty(),
            new RequestTemplate()
        );
        return new FeignException.NotFound("Not Found", request, null, java.util.Collections.emptyMap());
    }

    @Test
    @Transactional
    void createTacheAvecDeveloppeurInconnuEstRefusee() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        when(developpeurClient.getDeveloppeur(DEFAULT_DEVELOPPEUR_ID)).thenThrow(notFound("/api/developpeurs/" + DEFAULT_DEVELOPPEUR_ID));

        TacheDTO tacheDTO = tacheMapper.toDto(tache);
        restTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void createTacheAvecProjetInconnuEstRefusee() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        when(projetClient.getProjet(DEFAULT_PROJET_ID)).thenThrow(notFound("/api/projets/" + DEFAULT_PROJET_ID));

        TacheDTO tacheDTO = tacheMapper.toDto(tache);
        restTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void createTache() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);
        var returnedTacheDTO = om.readValue(
            restTacheMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            TacheDTO.class
        );

        // Validate the Tache in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedTache = tacheMapper.toEntity(returnedTacheDTO);
        assertTacheUpdatableFieldsEquals(returnedTache, getPersistedTache(returnedTache));

        insertedTache = returnedTache;
    }

    @Test
    @Transactional
    void createTacheWithExistingId() throws Exception {
        // Create the Tache with an existing ID
        tache.setId(1L);
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkIntituleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tache.setIntitule(null);

        // Create the Tache, which fails.
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        restTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDateCreationIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tache.setDateCreation(null);

        // Create the Tache, which fails.
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        restTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNbHeuresEstimeesIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        tache.setNbHeuresEstimees(null);

        // Create the Tache, which fails.
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        restTacheMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllTaches() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.saveAndFlush(tache);

        // Get all the tacheList
        restTacheMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(tache.getId().intValue())))
            .andExpect(jsonPath("$.[*].intitule").value(hasItem(DEFAULT_INTITULE)))
            .andExpect(jsonPath("$.[*].dateCreation").value(hasItem(DEFAULT_DATE_CREATION.toString())))
            .andExpect(jsonPath("$.[*].nbHeuresEstimees").value(hasItem(DEFAULT_NB_HEURES_ESTIMEES)))
            .andExpect(jsonPath("$.[*].nbHeuresReelles").value(hasItem(DEFAULT_NB_HEURES_REELLES)))
            .andExpect(jsonPath("$.[*].developpeurId").value(hasItem(DEFAULT_DEVELOPPEUR_ID.intValue())))
            .andExpect(jsonPath("$.[*].projetId").value(hasItem(DEFAULT_PROJET_ID.intValue())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTachesWithEagerRelationshipsIsEnabled() throws Exception {
        when(tacheServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTacheMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(tacheServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllTachesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(tacheServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restTacheMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(tacheRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getTache() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.saveAndFlush(tache);

        // Get the tache
        restTacheMockMvc
            .perform(get(ENTITY_API_URL_ID, tache.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(tache.getId().intValue()))
            .andExpect(jsonPath("$.intitule").value(DEFAULT_INTITULE))
            .andExpect(jsonPath("$.dateCreation").value(DEFAULT_DATE_CREATION.toString()))
            .andExpect(jsonPath("$.nbHeuresEstimees").value(DEFAULT_NB_HEURES_ESTIMEES))
            .andExpect(jsonPath("$.nbHeuresReelles").value(DEFAULT_NB_HEURES_REELLES))
            .andExpect(jsonPath("$.developpeurId").value(DEFAULT_DEVELOPPEUR_ID.intValue()))
            .andExpect(jsonPath("$.projetId").value(DEFAULT_PROJET_ID.intValue()));
    }

    @Test
    @Transactional
    void getNonExistingTache() throws Exception {
        // Get the tache
        restTacheMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingTache() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.saveAndFlush(tache);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tache
        Tache updatedTache = tacheRepository.findById(tache.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedTache are not directly saved in db
        em.detach(updatedTache);
        updatedTache
            .intitule(UPDATED_INTITULE)
            .dateCreation(UPDATED_DATE_CREATION)
            .nbHeuresEstimees(UPDATED_NB_HEURES_ESTIMEES)
            .nbHeuresReelles(UPDATED_NB_HEURES_REELLES)
            .developpeurId(UPDATED_DEVELOPPEUR_ID)
            .projetId(UPDATED_PROJET_ID);
        TacheDTO tacheDTO = tacheMapper.toDto(updatedTache);

        restTacheMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tacheDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO))
            )
            .andExpect(status().isOk());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedTacheToMatchAllProperties(updatedTache);
    }

    @Test
    @Transactional
    void putNonExistingTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTacheMockMvc
            .perform(
                put(ENTITY_API_URL_ID, tacheDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTacheMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(tacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTacheMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.saveAndFlush(tache);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the tache using partial update
        Tache partialUpdatedTache = new Tache();
        partialUpdatedTache.setId(tache.getId());

        partialUpdatedTache.dateCreation(UPDATED_DATE_CREATION).nbHeuresEstimees(UPDATED_NB_HEURES_ESTIMEES).projetId(UPDATED_PROJET_ID);

        restTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTache.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTache))
            )
            .andExpect(status().isOk());

        // Validate the Tache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTacheUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedTache, tache), getPersistedTache(tache));
    }

    @Test
    @Transactional
    void fullUpdateTacheWithPatch() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.saveAndFlush(tache);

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

        restTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedTache.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedTache))
            )
            .andExpect(status().isOk());

        // Validate the Tache in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertTacheUpdatableFieldsEquals(partialUpdatedTache, getPersistedTache(partialUpdatedTache));
    }

    @Test
    @Transactional
    void patchNonExistingTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, tacheDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTacheMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(tacheDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamTache() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        tache.setId(longCount.incrementAndGet());

        // Create the Tache
        TacheDTO tacheDTO = tacheMapper.toDto(tache);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restTacheMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(tacheDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Tache in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteTache() throws Exception {
        // Initialize the database
        insertedTache = tacheRepository.saveAndFlush(tache);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the tache
        restTacheMockMvc
            .perform(delete(ENTITY_API_URL_ID, tache.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return tacheRepository.count();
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
        return tacheRepository.findById(tache.getId()).orElseThrow();
    }

    protected void assertPersistedTacheToMatchAllProperties(Tache expectedTache) {
        assertTacheAllPropertiesEquals(expectedTache, getPersistedTache(expectedTache));
    }

    protected void assertPersistedTacheToMatchUpdatableProperties(Tache expectedTache) {
        assertTacheAllUpdatablePropertiesEquals(expectedTache, getPersistedTache(expectedTache));
    }
}
