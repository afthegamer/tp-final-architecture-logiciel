package fr.esgi.kanban.app.service.impl;

import fr.esgi.kanban.app.repository.ProjetRepository;
import fr.esgi.kanban.app.service.ProjetService;
import fr.esgi.kanban.app.service.dto.ProjetDTO;
import fr.esgi.kanban.app.service.mapper.ProjetMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.app.domain.Projet}.
 */
@Service
@Transactional
public class ProjetServiceImpl implements ProjetService {

    private static final Logger LOG = LoggerFactory.getLogger(ProjetServiceImpl.class);

    private final ProjetRepository projetRepository;

    private final ProjetMapper projetMapper;

    public ProjetServiceImpl(ProjetRepository projetRepository, ProjetMapper projetMapper) {
        this.projetRepository = projetRepository;
        this.projetMapper = projetMapper;
    }

    @Override
    public Mono<ProjetDTO> save(ProjetDTO projetDTO) {
        LOG.debug("Request to save Projet : {}", projetDTO);
        return projetRepository.save(projetMapper.toEntity(projetDTO)).map(projetMapper::toDto);
    }

    @Override
    public Mono<ProjetDTO> update(ProjetDTO projetDTO) {
        LOG.debug("Request to update Projet : {}", projetDTO);
        return projetRepository.save(projetMapper.toEntity(projetDTO)).map(projetMapper::toDto);
    }

    @Override
    public Mono<ProjetDTO> partialUpdate(ProjetDTO projetDTO) {
        LOG.debug("Request to partially update Projet : {}", projetDTO);

        return projetRepository
            .findById(projetDTO.getId())
            .map(existingProjet -> {
                projetMapper.partialUpdate(existingProjet, projetDTO);

                return existingProjet;
            })
            .flatMap(projetRepository::save)
            .map(projetMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ProjetDTO> findAll() {
        LOG.debug("Request to get all Projets");
        return projetRepository.findAll().map(projetMapper::toDto);
    }

    public Mono<Long> countAll() {
        return projetRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ProjetDTO> findOne(Long id) {
        LOG.debug("Request to get Projet : {}", id);
        return projetRepository.findById(id).map(projetMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Projet : {}", id);
        return projetRepository.deleteById(id);
    }
}
