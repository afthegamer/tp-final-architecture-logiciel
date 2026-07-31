package fr.esgi.kanban.projet.service.impl;

import fr.esgi.kanban.projet.domain.Projet;
import fr.esgi.kanban.projet.repository.ProjetRepository;
import fr.esgi.kanban.projet.service.ProjetService;
import fr.esgi.kanban.projet.service.dto.ProjetDTO;
import fr.esgi.kanban.projet.service.mapper.ProjetMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.projet.domain.Projet}.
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
    public ProjetDTO save(ProjetDTO projetDTO) {
        LOG.debug("Request to save Projet : {}", projetDTO);
        Projet projet = projetMapper.toEntity(projetDTO);
        projet = projetRepository.save(projet);
        return projetMapper.toDto(projet);
    }

    @Override
    public ProjetDTO update(ProjetDTO projetDTO) {
        LOG.debug("Request to update Projet : {}", projetDTO);
        Projet projet = projetMapper.toEntity(projetDTO);
        projet = projetRepository.save(projet);
        return projetMapper.toDto(projet);
    }

    @Override
    public Optional<ProjetDTO> partialUpdate(ProjetDTO projetDTO) {
        LOG.debug("Request to partially update Projet : {}", projetDTO);

        return projetRepository
            .findById(projetDTO.getId())
            .map(existingProjet -> {
                projetMapper.partialUpdate(existingProjet, projetDTO);

                return existingProjet;
            })
            .map(projetRepository::save)
            .map(projetMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjetDTO> findAll() {
        LOG.debug("Request to get all Projets");
        return projetRepository.findAll().stream().map(projetMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProjetDTO> findOne(Long id) {
        LOG.debug("Request to get Projet : {}", id);
        return projetRepository.findById(id).map(projetMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Projet : {}", id);
        projetRepository.deleteById(id);
    }
}
