package fr.esgi.kanban.app.web.rest;

import fr.esgi.kanban.app.repository.DeveloppeurRepository;
import fr.esgi.kanban.app.security.AuthoritiesConstants;
import fr.esgi.kanban.app.service.DeveloppeurService;
import fr.esgi.kanban.app.service.dto.DeveloppeurDTO;
import fr.esgi.kanban.app.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.reactive.ResponseUtil;

/**
 * REST controller for managing {@link fr.esgi.kanban.app.domain.Developpeur}.
 */
@RestController
@RequestMapping("/api/developpeurs")
public class DeveloppeurResource {

    private static final Logger LOG = LoggerFactory.getLogger(DeveloppeurResource.class);

    private static final String ENTITY_NAME = "developpeur";

    @Value("${jhipster.clientApp.name:myApp}")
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
    public Mono<ResponseEntity<DeveloppeurDTO>> createDeveloppeur(@Valid @RequestBody DeveloppeurDTO developpeurDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save Developpeur : {}", developpeurDTO);
        if (developpeurDTO.getId() != null) {
            throw new BadRequestAlertException("A new developpeur cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return developpeurService
            .save(developpeurDTO)
            .map(result -> {
                try {
                    return ResponseEntity.created(new URI("/api/developpeurs/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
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
    public Mono<ResponseEntity<DeveloppeurDTO>> updateDeveloppeur(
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

        return developpeurRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return developpeurService
                    .update(developpeurDTO)
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(result ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                            .body(result)
                    );
            });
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
    public Mono<ResponseEntity<DeveloppeurDTO>> partialUpdateDeveloppeur(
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

        return developpeurRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<DeveloppeurDTO> result = developpeurService.partialUpdate(developpeurDTO);

                return result
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(res ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, res.getId().toString()))
                            .body(res)
                    );
            });
    }

    /**
     * {@code GET  /developpeurs} : get all the Developpeurs.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Developpeurs in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<DeveloppeurDTO>> getAllDeveloppeurs() {
        LOG.debug("REST request to get all Developpeurs");
        return developpeurService.findAll().collectList();
    }

    /**
     * {@code GET  /developpeurs} : get all the Developpeurs as a stream.
     * @return the {@link Flux} of Developpeurs.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<DeveloppeurDTO> getAllDeveloppeursAsStream() {
        LOG.debug("REST request to get all Developpeurs as a stream");
        return developpeurService.findAll();
    }

    /**
     * {@code GET  /developpeurs/:id} : get the "id" developpeur.
     *
     * @param id the id of the developpeurDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the developpeurDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<DeveloppeurDTO>> getDeveloppeur(@PathVariable("id") Long id) {
        LOG.debug("REST request to get Developpeur : {}", id);
        Mono<DeveloppeurDTO> developpeurDTO = developpeurService.findOne(id);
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
    public Mono<ResponseEntity<Void>> deleteDeveloppeur(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete Developpeur : {}", id);
        return developpeurService
            .delete(id)
            .then(
                Mono.just(
                    ResponseEntity.noContent()
                        .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
                        .build()
                )
            );
    }
}
