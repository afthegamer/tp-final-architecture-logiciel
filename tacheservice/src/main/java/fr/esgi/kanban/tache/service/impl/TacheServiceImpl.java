package fr.esgi.kanban.tache.service.impl;

import fr.esgi.kanban.tache.domain.Tache;
import fr.esgi.kanban.tache.repository.TacheRepository;
import fr.esgi.kanban.tache.service.TacheService;
import fr.esgi.kanban.tache.service.dto.TacheDTO;
import fr.esgi.kanban.tache.service.mapper.TacheMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.tache.domain.Tache}.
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
    public TacheDTO save(TacheDTO tacheDTO) {
        LOG.debug("Request to save Tache : {}", tacheDTO);
        Tache tache = tacheMapper.toEntity(tacheDTO);
        tache = tacheRepository.save(tache);
        return tacheMapper.toDto(tache);
    }

    @Override
    public TacheDTO update(TacheDTO tacheDTO) {
        LOG.debug("Request to update Tache : {}", tacheDTO);
        Tache tache = tacheMapper.toEntity(tacheDTO);
        tache = tacheRepository.save(tache);
        return tacheMapper.toDto(tache);
    }

    @Override
    public Optional<TacheDTO> partialUpdate(TacheDTO tacheDTO) {
        LOG.debug("Request to partially update Tache : {}", tacheDTO);

        return tacheRepository
            .findById(tacheDTO.getId())
            .map(existingTache -> {
                tacheMapper.partialUpdate(existingTache, tacheDTO);

                return existingTache;
            })
            .map(tacheRepository::save)
            .map(tacheMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TacheDTO> findAll() {
        LOG.debug("Request to get all Taches");
        return tacheRepository.findAll().stream().map(tacheMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    public Page<TacheDTO> findAllWithEagerRelationships(Pageable pageable) {
        return tacheRepository.findAllWithEagerRelationships(pageable).map(tacheMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TacheDTO> findOne(Long id) {
        LOG.debug("Request to get Tache : {}", id);
        return tacheRepository.findOneWithEagerRelationships(id).map(tacheMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Tache : {}", id);
        tacheRepository.deleteById(id);
    }
}
