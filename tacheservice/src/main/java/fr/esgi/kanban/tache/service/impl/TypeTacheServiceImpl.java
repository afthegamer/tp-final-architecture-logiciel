package fr.esgi.kanban.tache.service.impl;

import fr.esgi.kanban.tache.domain.TypeTache;
import fr.esgi.kanban.tache.repository.TypeTacheRepository;
import fr.esgi.kanban.tache.service.TypeTacheService;
import fr.esgi.kanban.tache.service.dto.TypeTacheDTO;
import fr.esgi.kanban.tache.service.mapper.TypeTacheMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.tache.domain.TypeTache}.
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
    public TypeTacheDTO save(TypeTacheDTO typeTacheDTO) {
        LOG.debug("Request to save TypeTache : {}", typeTacheDTO);
        TypeTache typeTache = typeTacheMapper.toEntity(typeTacheDTO);
        typeTache = typeTacheRepository.save(typeTache);
        return typeTacheMapper.toDto(typeTache);
    }

    @Override
    public TypeTacheDTO update(TypeTacheDTO typeTacheDTO) {
        LOG.debug("Request to update TypeTache : {}", typeTacheDTO);
        TypeTache typeTache = typeTacheMapper.toEntity(typeTacheDTO);
        typeTache = typeTacheRepository.save(typeTache);
        return typeTacheMapper.toDto(typeTache);
    }

    @Override
    public Optional<TypeTacheDTO> partialUpdate(TypeTacheDTO typeTacheDTO) {
        LOG.debug("Request to partially update TypeTache : {}", typeTacheDTO);

        return typeTacheRepository
            .findById(typeTacheDTO.getId())
            .map(existingTypeTache -> {
                typeTacheMapper.partialUpdate(existingTypeTache, typeTacheDTO);

                return existingTypeTache;
            })
            .map(typeTacheRepository::save)
            .map(typeTacheMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TypeTacheDTO> findAll() {
        LOG.debug("Request to get all TypeTaches");
        return typeTacheRepository.findAll().stream().map(typeTacheMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TypeTacheDTO> findOne(Long id) {
        LOG.debug("Request to get TypeTache : {}", id);
        return typeTacheRepository.findById(id).map(typeTacheMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete TypeTache : {}", id);
        typeTacheRepository.deleteById(id);
    }
}
