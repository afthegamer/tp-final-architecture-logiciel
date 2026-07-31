package fr.esgi.kanban.tache.web.rest;

import feign.FeignException;
import fr.esgi.kanban.tache.client.DeveloppeurClient;
import fr.esgi.kanban.tache.client.ProjetClient;
import fr.esgi.kanban.tache.repository.TacheRepository;
import fr.esgi.kanban.tache.service.TacheService;
import fr.esgi.kanban.tache.service.dto.TacheDTO;
import fr.esgi.kanban.tache.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link fr.esgi.kanban.tache.domain.Tache}.
 */
@RestController
@RequestMapping("/api/taches")
public class TacheResource {

    private static final Logger LOG = LoggerFactory.getLogger(TacheResource.class);

    private static final String ENTITY_NAME = "tacheserviceTache";

    @Value("${jhipster.clientApp.name:tacheservice}")
    private String applicationName;

    private final TacheService tacheService;

    private final TacheRepository tacheRepository;

    private final DeveloppeurClient developpeurClient;

    private final ProjetClient projetClient;

    public TacheResource(
        TacheService tacheService,
        TacheRepository tacheRepository,
        DeveloppeurClient developpeurClient,
        ProjetClient projetClient
    ) {
        this.tacheService = tacheService;
        this.tacheRepository = tacheRepository;
        this.developpeurClient = developpeurClient;
        this.projetClient = projetClient;
    }

    private void verifierReferences(TacheDTO tacheDTO) {
        if (tacheDTO.getDeveloppeurId() != null) {
            try {
                developpeurClient.getDeveloppeur(tacheDTO.getDeveloppeurId());
            } catch (FeignException.NotFound e) {
                throw new BadRequestAlertException("Le developpeur reference n'existe pas", ENTITY_NAME, "developpeurinconnu");
            }
        }
        if (tacheDTO.getProjetId() != null) {
            try {
                projetClient.getProjet(tacheDTO.getProjetId());
            } catch (FeignException.NotFound e) {
                throw new BadRequestAlertException("Le projet reference n'existe pas", ENTITY_NAME, "projetinconnu");
            }
        }
    }

    /**
     * {@code POST  /taches} : Create a new tache.
     *
     * @param tacheDTO the tacheDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new tacheDTO, or with status {@code 400 (Bad Request)} if the tache has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<TacheDTO> createTache(@Valid @RequestBody TacheDTO tacheDTO) throws URISyntaxException {
        LOG.debug("REST request to save Tache : {}", tacheDTO);
        if (tacheDTO.getId() != null) {
            throw new BadRequestAlertException("A new tache cannot already have an ID", ENTITY_NAME, "idexists");
        }
        verifierReferences(tacheDTO);
        tacheDTO = tacheService.save(tacheDTO);
        return ResponseEntity.created(new URI("/api/taches/" + tacheDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, tacheDTO.getId().toString()))
            .body(tacheDTO);
    }

    /**
     * {@code PUT  /taches/:id} : Updates an existing tache.
     *
     * @param id the id of the tacheDTO to save.
     * @param tacheDTO the tacheDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tacheDTO,
     * or with status {@code 400 (Bad Request)} if the tacheDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the tacheDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TacheDTO> updateTache(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TacheDTO tacheDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Tache : {}, {}", id, tacheDTO);
        if (tacheDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tacheDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tacheRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        verifierReferences(tacheDTO);
        tacheDTO = tacheService.update(tacheDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tacheDTO.getId().toString()))
            .body(tacheDTO);
    }

    /**
     * {@code PATCH  /taches/:id} : Partial updates given fields of an existing tache, field will ignore if it is null
     *
     * @param id the id of the tacheDTO to save.
     * @param tacheDTO the tacheDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated tacheDTO,
     * or with status {@code 400 (Bad Request)} if the tacheDTO is not valid,
     * or with status {@code 404 (Not Found)} if the tacheDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the tacheDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<TacheDTO> partialUpdateTache(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TacheDTO tacheDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Tache partially : {}, {}", id, tacheDTO);
        if (tacheDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, tacheDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!tacheRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        verifierReferences(tacheDTO);

        Optional<TacheDTO> result = tacheService.partialUpdate(tacheDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, tacheDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /taches} : get all the Taches.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Taches in body.
     */
    @GetMapping("")
    public List<TacheDTO> getAllTaches(@RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload) {
        LOG.debug("REST request to get all Taches");
        return tacheService.findAll();
    }

    /**
     * {@code GET  /taches/:id} : get the "id" tache.
     *
     * @param id the id of the tacheDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the tacheDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TacheDTO> getTache(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Tache : {}", id);
        Optional<TacheDTO> tacheDTO = tacheService.findOne(id);
        return ResponseUtil.wrapOrNotFound(tacheDTO);
    }

    /**
     * {@code DELETE  /taches/:id} : delete the "id" tache.
     *
     * @param id the id of the tacheDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTache(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Tache : {}", id);
        tacheService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
