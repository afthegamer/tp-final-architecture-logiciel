package fr.esgi.kanban.tache.service.impl;

import fr.esgi.kanban.tache.domain.Colonne;
import fr.esgi.kanban.tache.repository.ColonneRepository;
import fr.esgi.kanban.tache.service.ColonneService;
import fr.esgi.kanban.tache.service.dto.ColonneDTO;
import fr.esgi.kanban.tache.service.mapper.ColonneMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.tache.domain.Colonne}.
 */
@Service
@Transactional
public class ColonneServiceImpl implements ColonneService {

    private static final Logger LOG = LoggerFactory.getLogger(ColonneServiceImpl.class);

    private final ColonneRepository colonneRepository;

    private final ColonneMapper colonneMapper;

    public ColonneServiceImpl(ColonneRepository colonneRepository, ColonneMapper colonneMapper) {
        this.colonneRepository = colonneRepository;
        this.colonneMapper = colonneMapper;
    }

    @Override
    public ColonneDTO save(ColonneDTO colonneDTO) {
        LOG.debug("Request to save Colonne : {}", colonneDTO);
        Colonne colonne = colonneMapper.toEntity(colonneDTO);
        colonne = colonneRepository.save(colonne);
        return colonneMapper.toDto(colonne);
    }

    @Override
    public ColonneDTO update(ColonneDTO colonneDTO) {
        LOG.debug("Request to update Colonne : {}", colonneDTO);
        Colonne colonne = colonneMapper.toEntity(colonneDTO);
        colonne = colonneRepository.save(colonne);
        return colonneMapper.toDto(colonne);
    }

    @Override
    public Optional<ColonneDTO> partialUpdate(ColonneDTO colonneDTO) {
        LOG.debug("Request to partially update Colonne : {}", colonneDTO);

        return colonneRepository
            .findById(colonneDTO.getId())
            .map(existingColonne -> {
                colonneMapper.partialUpdate(existingColonne, colonneDTO);

                return existingColonne;
            })
            .map(colonneRepository::save)
            .map(colonneMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ColonneDTO> findAll() {
        LOG.debug("Request to get all Colonnes");
        return colonneRepository.findAll().stream().map(colonneMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ColonneDTO> findOne(Long id) {
        LOG.debug("Request to get Colonne : {}", id);
        return colonneRepository.findById(id).map(colonneMapper::toDto);
    }

    @Override
    public void delete(Long id) {
        LOG.debug("Request to delete Colonne : {}", id);
        colonneRepository.deleteById(id);
    }
}
