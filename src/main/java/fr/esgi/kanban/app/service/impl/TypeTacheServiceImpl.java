package fr.esgi.kanban.app.service.impl;

import fr.esgi.kanban.app.repository.TypeTacheRepository;
import fr.esgi.kanban.app.service.TypeTacheService;
import fr.esgi.kanban.app.service.dto.TypeTacheDTO;
import fr.esgi.kanban.app.service.mapper.TypeTacheMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.app.domain.TypeTache}.
 */
@Service
@Transactional
public class TypeTacheServiceImpl implements TypeTacheService {

    private static final Logger LOG = LoggerFactory.getLogger(TypeTacheServiceImpl.class);

    private final TypeTacheRepository typeTacheRepository;

    private final TypeTacheMapper typeTacheMapper;

    public TypeTacheServiceImpl(TypeTacheRepository typeTacheRepository, TypeTacheMapper typeTacheMapper) {
        this.typeTacheRepository = typeTacheRepository;
        this.typeTacheMapper = typeTacheMapper;
    }

    @Override
    public Mono<TypeTacheDTO> save(TypeTacheDTO typeTacheDTO) {
        LOG.debug("Request to save TypeTache : {}", typeTacheDTO);
        return typeTacheRepository.save(typeTacheMapper.toEntity(typeTacheDTO)).map(typeTacheMapper::toDto);
    }

    @Override
    public Mono<TypeTacheDTO> update(TypeTacheDTO typeTacheDTO) {
        LOG.debug("Request to update TypeTache : {}", typeTacheDTO);
        return typeTacheRepository.save(typeTacheMapper.toEntity(typeTacheDTO)).map(typeTacheMapper::toDto);
    }

    @Override
    public Mono<TypeTacheDTO> partialUpdate(TypeTacheDTO typeTacheDTO) {
        LOG.debug("Request to partially update TypeTache : {}", typeTacheDTO);

        return typeTacheRepository
            .findById(typeTacheDTO.getId())
            .map(existingTypeTache -> {
                typeTacheMapper.partialUpdate(existingTypeTache, typeTacheDTO);

                return existingTypeTache;
            })
            .flatMap(typeTacheRepository::save)
            .map(typeTacheMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<TypeTacheDTO> findAll() {
        LOG.debug("Request to get all TypeTaches");
        return typeTacheRepository.findAll().map(typeTacheMapper::toDto);
    }

    public Mono<Long> countAll() {
        return typeTacheRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<TypeTacheDTO> findOne(Long id) {
        LOG.debug("Request to get TypeTache : {}", id);
        return typeTacheRepository.findById(id).map(typeTacheMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete TypeTache : {}", id);
        return typeTacheRepository.deleteById(id);
    }
}
