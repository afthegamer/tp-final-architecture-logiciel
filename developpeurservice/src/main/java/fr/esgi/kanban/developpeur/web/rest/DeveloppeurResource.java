package fr.esgi.kanban.developpeur.web.rest;

import fr.esgi.kanban.developpeur.repository.DeveloppeurRepository;
import fr.esgi.kanban.developpeur.security.AuthoritiesConstants;
import fr.esgi.kanban.developpeur.service.DeveloppeurService;
import fr.esgi.kanban.developpeur.service.dto.DeveloppeurDTO;
import fr.esgi.kanban.developpeur.web.rest.errors.BadRequestAlertException;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link fr.esgi.kanban.developpeur.domain.Developpeur}.
 */
@RestController
@RequestMapping("/api/developpeurs")
public class DeveloppeurResource {

    private static final Logger LOG = LoggerFactory.getLogger(DeveloppeurResource.class);

    private static final String ENTITY_NAME = "developpeurserviceDeveloppeur";

    @Value("${jhipster.clientApp.name:developpeurservice}")
    private String applicationName;

    private final DeveloppeurService developpeurService;

    private final DeveloppeurRepository developpeurRepository;

    public DeveloppeurResource(DeveloppeurService developpeurService, DeveloppeurRepository developpeurRepository) {
        this.developpeurService = developpeurService;
        this.developpeurRepository = developpeurRepository;
    }

    /**
     * {@code POST  /developpeurs} : Create a new developpeur.
     *
     * @param developpeurDTO the developpeurDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new developpeurDTO, or with status {@code 400 (Bad Request)} if the developpeur has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<DeveloppeurDTO> createDeveloppeur(@Valid @RequestBody DeveloppeurDTO developpeurDTO) throws URISyntaxException {
        LOG.debug("REST request to save Developpeur : {}", developpeurDTO);
        if (developpeurDTO.getId() != null) {
            throw new BadRequestAlertException("A new developpeur cannot already have an ID", ENTITY_NAME, "idexists");
        }
        developpeurDTO = developpeurService.save(developpeurDTO);
        return ResponseEntity.created(new URI("/api/developpeurs/" + developpeurDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, developpeurDTO.getId().toString()))
            .body(developpeurDTO);
    }

    /**
     * {@code PUT  /developpeurs/:id} : Updates an existing developpeur.
     *
     * @param id the id of the developpeurDTO to save.
     * @param developpeurDTO the developpeurDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated developpeurDTO,
     * or with status {@code 400 (Bad Request)} if the developpeurDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the developpeurDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<DeveloppeurDTO> updateDeveloppeur(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody DeveloppeurDTO developpeurDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Developpeur : {}, {}", id, developpeurDTO);
        if (developpeurDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, developpeurDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!developpeurRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        developpeurDTO = developpeurService.update(developpeurDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, developpeurDTO.getId().toString()))
            .body(developpeurDTO);
    }

    /**
     * {@code PATCH  /developpeurs/:id} : Partial updates given fields of an existing developpeur, field will ignore if it is null
     *
     * @param id the id of the developpeurDTO to save.
     * @param developpeurDTO the developpeurDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated developpeurDTO,
     * or with status {@code 400 (Bad Request)} if the developpeurDTO is not valid,
     * or with status {@code 404 (Not Found)} if the developpeurDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the developpeurDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<DeveloppeurDTO> partialUpdateDeveloppeur(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody DeveloppeurDTO developpeurDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Developpeur partially : {}, {}", id, developpeurDTO);
        if (developpeurDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, developpeurDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!developpeurRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<DeveloppeurDTO> result = developpeurService.partialUpdate(developpeurDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, developpeurDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /developpeurs} : get all the Developpeurs.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Developpeurs in body.
     */
    @GetMapping("")
    public List<DeveloppeurDTO> getAllDeveloppeurs() {
        LOG.debug("REST request to get all Developpeurs");
        return developpeurService.findAll();
    }

    /**
     * {@code GET  /developpeurs/:id} : get the "id" developpeur.
     *
     * @param id the id of the developpeurDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the developpeurDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<DeveloppeurDTO> getDeveloppeur(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Developpeur : {}", id);
        Optional<DeveloppeurDTO> developpeurDTO = developpeurService.findOne(id);
        return ResponseUtil.wrapOrNotFound(developpeurDTO);
    }

    /**
     * {@code DELETE  /developpeurs/:id} : delete the "id" developpeur.
     *
     * @param id the id of the developpeurDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<Void> deleteDeveloppeur(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Developpeur : {}", id);
        developpeurService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
