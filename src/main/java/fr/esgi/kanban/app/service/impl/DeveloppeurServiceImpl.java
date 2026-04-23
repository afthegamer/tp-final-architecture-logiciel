package fr.esgi.kanban.app.service.impl;

import fr.esgi.kanban.app.repository.DeveloppeurRepository;
import fr.esgi.kanban.app.service.DeveloppeurService;
import fr.esgi.kanban.app.service.dto.DeveloppeurDTO;
import fr.esgi.kanban.app.service.mapper.DeveloppeurMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.app.domain.Developpeur}.
 */
@Service
@Transactional
public class DeveloppeurServiceImpl implements DeveloppeurService {

    private static final Logger LOG = LoggerFactory.getLogger(DeveloppeurServiceImpl.class);

    private final DeveloppeurRepository developpeurRepository;

    private final DeveloppeurMapper developpeurMapper;

    public DeveloppeurServiceImpl(DeveloppeurRepository developpeurRepository, DeveloppeurMapper developpeurMapper) {
        this.developpeurRepository = developpeurRepository;
        this.developpeurMapper = developpeurMapper;
    }

    @Override
    public Mono<DeveloppeurDTO> save(DeveloppeurDTO developpeurDTO) {
        LOG.debug("Request to save Developpeur : {}", developpeurDTO);
        return developpeurRepository.save(developpeurMapper.toEntity(developpeurDTO)).map(developpeurMapper::toDto);
    }

    @Override
    public Mono<DeveloppeurDTO> update(DeveloppeurDTO developpeurDTO) {
        LOG.debug("Request to update Developpeur : {}", developpeurDTO);
        return developpeurRepository.save(developpeurMapper.toEntity(developpeurDTO)).map(developpeurMapper::toDto);
    }

    @Override
    public Mono<DeveloppeurDTO> partialUpdate(DeveloppeurDTO developpeurDTO) {
        LOG.debug("Request to partially update Developpeur : {}", developpeurDTO);

        return developpeurRepository
            .findById(developpeurDTO.getId())
            .map(existingDeveloppeur -> {
                developpeurMapper.partialUpdate(existingDeveloppeur, developpeurDTO);

                return existingDeveloppeur;
            })
            .flatMap(developpeurRepository::save)
            .map(developpeurMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<DeveloppeurDTO> findAll() {
        LOG.debug("Request to get all Developpeurs");
        return developpeurRepository.findAll().map(developpeurMapper::toDto);
    }

    public Mono<Long> countAll() {
        return developpeurRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<DeveloppeurDTO> findOne(Long id) {
        LOG.debug("Request to get Developpeur : {}", id);
        return developpeurRepository.findById(id).map(developpeurMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Developpeur : {}", id);
        return developpeurRepository.deleteById(id);
    }
}
