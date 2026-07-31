package fr.esgi.kanban.developpeur.service.impl;

import fr.esgi.kanban.developpeur.domain.Developpeur;
import fr.esgi.kanban.developpeur.repository.DeveloppeurRepository;
import fr.esgi.kanban.developpeur.service.DeveloppeurService;
import fr.esgi.kanban.developpeur.service.dto.DeveloppeurDTO;
import fr.esgi.kanban.developpeur.service.mapper.DeveloppeurMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.developpeur.domain.Developpeur}.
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
    public DeveloppeurDTO save(DeveloppeurDTO developpeurDTO) {
        LOG.debug("Request to save Developpeur : {}", developpeurDTO);
        Developpeur developpeur = developpeurMapper.toEntity(developpeurDTO);
        developpeur = developpeurRepository.save(developpeur);
        return developpeurMapper.toDto(developpeur);
    }

    @Override
    public DeveloppeurDTO update(DeveloppeurDTO developpeurDTO) {
        LOG.debug("Request to update Developpeur : {}", developpeurDTO);
        Developpeur developpeur = developpeurMapper.toEntity(developpeurDTO);
        developpeur = developpeurRepository.save(developpeur);
        return developpeurMapper.toDto(developpeur);
    }

    @Override
    public Optional<DeveloppeurDTO> partialUpdate(DeveloppeurDTO developpeurDTO) {
        LOG.debug("Request to partially update Developpeur : {}", developpeurDTO);

        return developpeurRepository
            .findById(developpeurDTO.getId())
            .map(existingDeveloppeur -> {
                developpeurMapper.partialUpdate(existingDeveloppeur, developpeurDTO);

                return existingDeveloppeur;
            })
            .map(developpeurRepository::save)
            .map(developpeurMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DeveloppeurDTO> findAll() {
        LOG.debug("Request to get all Developpeurs");
        return developpeurRepository.findAll().stream().map(developpeurMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DeveloppeurDTO> findOne(Long id) {
        LOG.debug("Request to get Developpeur : {}", id);
        return developpeurRepository.findById(id).map(developpeurMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Developpeur : {}", id);
        developpeurRepository.deleteById(id);
    }
}
