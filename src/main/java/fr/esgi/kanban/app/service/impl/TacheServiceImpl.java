package fr.esgi.kanban.app.service.impl;

import fr.esgi.kanban.app.repository.TacheRepository;
import fr.esgi.kanban.app.service.TacheService;
import fr.esgi.kanban.app.service.dto.TacheDTO;
import fr.esgi.kanban.app.service.mapper.TacheMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.app.domain.Tache}.
 */
@Service
@Transactional
public class TacheServiceImpl implements TacheService {

    private static final Logger LOG = LoggerFactory.getLogger(TacheServiceImpl.class);

    private final TacheRepository tacheRepository;

    private final TacheMapper tacheMapper;

    public TacheServiceImpl(TacheRepository tacheRepository, TacheMapper tacheMapper) {
        this.tacheRepository = tacheRepository;
        this.tacheMapper = tacheMapper;
    }

    @Override
    public Mono<TacheDTO> save(TacheDTO tacheDTO) {
        LOG.debug("Request to save Tache : {}", tacheDTO);
        return tacheRepository.save(tacheMapper.toEntity(tacheDTO)).map(tacheMapper::toDto);
    }

    @Override
    public Mono<TacheDTO> update(TacheDTO tacheDTO) {
        LOG.debug("Request to update Tache : {}", tacheDTO);
        return tacheRepository.save(tacheMapper.toEntity(tacheDTO)).map(tacheMapper::toDto);
    }

    @Override
    public Mono<TacheDTO> partialUpdate(TacheDTO tacheDTO) {
        LOG.debug("Request to partially update Tache : {}", tacheDTO);

        return tacheRepository
            .findById(tacheDTO.getId())
            .map(existingTache -> {
                tacheMapper.partialUpdate(existingTache, tacheDTO);

                return existingTache;
            })
            .flatMap(tacheRepository::save)
            .map(tacheMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<TacheDTO> findAll() {
        LOG.debug("Request to get all Taches");
        return tacheRepository.findAll().map(tacheMapper::toDto);
    }

    public Mono<Long> countAll() {
        return tacheRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<TacheDTO> findOne(Long id) {
        LOG.debug("Request to get Tache : {}", id);
        return tacheRepository.findById(id).map(tacheMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Tache : {}", id);
        return tacheRepository.deleteById(id);
    }
}
