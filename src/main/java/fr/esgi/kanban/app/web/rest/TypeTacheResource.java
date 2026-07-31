package fr.esgi.kanban.app.web.rest;

import fr.esgi.kanban.app.repository.TypeTacheRepository;
import fr.esgi.kanban.app.security.AuthoritiesConstants;
import fr.esgi.kanban.app.service.TypeTacheService;
import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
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
 * REST controller for managing {@link fr.esgi.kanban.app.domain.TypeTache}.
 */
@RestController
@RequestMapping("/api/type-taches")
public class TypeTacheResource {

    private static final Logger LOG = LoggerFactory.getLogger(TypeTacheResource.class);

    private static final String ENTITY_NAME = "typeTache";

    @Value("${jhipster.clientApp.name:myApp}")
    private String applicationName;

    private final TypeTacheService typeTacheService;

    private final TypeTacheRepository typeTacheRepository;

    public TypeTacheResource(TypeTacheService typeTacheService, TypeTacheRepository typeTacheRepository) {
        this.typeTacheService = typeTacheService;
        this.typeTacheRepository = typeTacheRepository;
    }

    /**
     * {@code POST  /type-taches} : Create a new typeTache.
     *
     * @param typeTacheDTO the typeTacheDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new typeTacheDTO, or with status {@code 400 (Bad Request)} if the typeTache has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public Mono<ResponseEntity<TypeTacheDTO>> createTypeTache(@Valid @RequestBody TypeTacheDTO typeTacheDTO) throws URISyntaxException {
        LOG.debug("REST request to save TypeTache : {}", typeTacheDTO);
        if (typeTacheDTO.getId() != null) {
            throw new BadRequestAlertException("A new typeTache cannot already have an ID", ENTITY_NAME, "idexists");
        }
        return typeTacheService
            .save(typeTacheDTO)
            .map(result -> {
                try {
                    return ResponseEntity.created(new URI("/api/type-taches/" + result.getId()))
                        .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                        .body(result);
                } catch (URISyntaxException e) {
                    throw new RuntimeException(e);
                }
            });
    }

    /**
     * {@code PUT  /type-taches/:id} : Updates an existing typeTache.
     *
     * @param id the id of the typeTacheDTO to save.
     * @param typeTacheDTO the typeTacheDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated typeTacheDTO,
     * or with status {@code 400 (Bad Request)} if the typeTacheDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the typeTacheDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public Mono<ResponseEntity<TypeTacheDTO>> updateTypeTache(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody TypeTacheDTO typeTacheDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update TypeTache : {}, {}", id, typeTacheDTO);
        if (typeTacheDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, typeTacheDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return typeTacheRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                return typeTacheService
                    .update(typeTacheDTO)
                    .switchIfEmpty(Mono.error(new ResponseStatusException(HttpStatus.NOT_FOUND)))
                    .map(result ->
                        ResponseEntity.ok()
                            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, result.getId().toString()))
                            .body(result)
                    );
            });
    }

    /**
     * {@code PATCH  /type-taches/:id} : Partial updates given fields of an existing typeTache, field will ignore if it is null
     *
     * @param id the id of the typeTacheDTO to save.
     * @param typeTacheDTO the typeTacheDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated typeTacheDTO,
     * or with status {@code 400 (Bad Request)} if the typeTacheDTO is not valid,
     * or with status {@code 404 (Not Found)} if the typeTacheDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the typeTacheDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public Mono<ResponseEntity<TypeTacheDTO>> partialUpdateTypeTache(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody TypeTacheDTO typeTacheDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update TypeTache partially : {}, {}", id, typeTacheDTO);
        if (typeTacheDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, typeTacheDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        return typeTacheRepository
            .existsById(id)
            .flatMap(exists -> {
                if (!exists) {
                    return Mono.error(new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound"));
                }

                Mono<TypeTacheDTO> result = typeTacheService.partialUpdate(typeTacheDTO);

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
     * {@code GET  /type-taches} : get all the Type Taches.
     *
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of Type Taches in body.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_JSON_VALUE)
    public Mono<List<TypeTacheDTO>> getAllTypeTaches() {
        LOG.debug("REST request to get all TypeTaches");
        return typeTacheService.findAll().collectList();
    }

    /**
     * {@code GET  /type-taches} : get all the Type Taches as a stream.
     * @return the {@link Flux} of Type Taches.
     */
    @GetMapping(value = "", produces = MediaType.APPLICATION_NDJSON_VALUE)
    public Flux<TypeTacheDTO> getAllTypeTachesAsStream() {
        LOG.debug("REST request to get all TypeTaches as a stream");
        return typeTacheService.findAll();
    }

    /**
     * {@code GET  /type-taches/:id} : get the "id" typeTache.
     *
     * @param id the id of the typeTacheDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the typeTacheDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<TypeTacheDTO>> getTypeTache(@PathVariable("id") Long id) {
        LOG.debug("REST request to get TypeTache : {}", id);
        Mono<TypeTacheDTO> typeTacheDTO = typeTacheService.findOne(id);
        return ResponseUtil.wrapOrNotFound(typeTacheDTO);
    }

    /**
     * {@code DELETE  /type-taches/:id} : delete the "id" typeTache.
     *
     * @param id the id of the typeTacheDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(\"" + AuthoritiesConstants.ADMIN + "\")")
    public Mono<ResponseEntity<Void>> deleteTypeTache(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete TypeTache : {}", id);
        return typeTacheService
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
