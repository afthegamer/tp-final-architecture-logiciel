package fr.esgi.kanban.tache.web.rest;

import fr.esgi.kanban.tache.repository.ColonneRepository;
import fr.esgi.kanban.tache.security.AuthoritiesConstants;
import fr.esgi.kanban.tache.service.ColonneService;
import fr.esgi.kanban.tache.service.dto.ColonneDTO;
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
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link fr.esgi.kanban.tache.domain.Colonne}.
 */
@RestController
@RequestMapping("/api/colonnes")
public class ColonneResource {

    private static final Logger LOG = LoggerFactory.getLogger(ColonneResource.class);

    private static final String ENTITY_NAME = "tacheserviceColonne";

    @Value("${jhipster.clientApp.name:tacheservice}")
    private String applicationName;

    private final ColonneService colonneService;

    private final ColonneRepository colonneRepository;

    public ColonneResource(ColonneService colonneService, ColonneRepository colonneRepository) {
        this.colonneService = colonneService;
        this.colonneRepository = colonneRepository;
    }

    /**
     * {@code POST  /colonnes} : Create a new colonne.
     *
     * @param colonneDTO the colonneDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new colonneDTO, or with status {@code 400 (Bad Request)} if the colonne has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<ColonneDTO> createColonne(@Valid @RequestBody ColonneDTO colonneDTO) throws URISyntaxException {
        LOG.debug("REST request to save Colonne : {}", colonneDTO);
        if (colonneDTO.getId() != null) {
            throw new BadRequestAlertException("A new colonne cannot already have an ID", ENTITY_NAME, "idexists");
        }
        colonneDTO = colonneService.save(colonneDTO);
        return ResponseEntity.created(new URI("/api/colonnes/" + colonneDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, true, ENTITY_NAME, colonneDTO.getId().toString()))
            .body(colonneDTO);
    }

    /**
     * {@code PUT  /colonnes/:id} : Updates an existing colonne.
     *
     * @param id the id of the colonneDTO to save.
     * @param colonneDTO the colonneDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated colonneDTO,
     * or with status {@code 400 (Bad Request)} if the colonneDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the colonneDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<ColonneDTO> updateColonne(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody ColonneDTO colonneDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update Colonne : {}, {}", id, colonneDTO);
        if (colonneDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, colonneDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!colonneRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        colonneDTO = colonneService.update(colonneDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, colonneDTO.getId().toString()))
            .body(colonneDTO);
    }

    /**
     * {@code PATCH  /colonnes/:id} : Partial updates given fields of an existing colonne, field will ignore if it is null
     *
     * @param id the id of the colonneDTO to save.
     * @param colonneDTO the colonneDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated colonneDTO,
     * or with status {@code 400 (Bad Request)} if the colonneDTO is not valid,
     * or with status {@code 404 (Not Found)} if the colonneDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the colonneDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<ColonneDTO> partialUpdateColonne(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody ColonneDTO colonneDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update Colonne partially : {}, {}", id, colonneDTO);
        if (colonneDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, colonneDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!colonneRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<ColonneDTO> result = colonneService.partialUpdate(colonneDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, true, ENTITY_NAME, colonneDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /colonnes} : get all the Colonnes.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Colonnes in body.
     */
    @GetMapping("")
    public List<ColonneDTO> getAllColonnes() {
        LOG.debug("REST request to get all Colonnes");
        return colonneService.findAll();
    }

    /**
     * {@code GET  /colonnes/:id} : get the "id" colonne.
     *
     * @param id the id of the colonneDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the colonneDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<ColonneDTO> getColonne(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Colonne : {}", id);
        Optional<ColonneDTO> colonneDTO = colonneService.findOne(id);
        return ResponseUtil.wrapOrNotFound(colonneDTO);
    }

    /**
     * {@code DELETE  /colonnes/:id} : delete the "id" colonne.
     *
     * @param id the id of the colonneDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public ResponseEntity<Void> deleteColonne(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Colonne : {}", id);
        colonneService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, true, ENTITY_NAME, id.toString()))
            .build();
    }
}
