package fr.esgi.kanban.app.service.impl;

import fr.esgi.kanban.app.repository.ColonneRepository;
import fr.esgi.kanban.app.service.ColonneService;
import fr.esgi.kanban.app.service.dto.ColonneDTO;
import fr.esgi.kanban.app.service.mapper.ColonneMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Service Implementation for managing {@link fr.esgi.kanban.app.domain.Colonne}.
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
    public Mono<ColonneDTO> save(ColonneDTO colonneDTO) {
        LOG.debug("Request to save Colonne : {}", colonneDTO);
        return colonneRepository.save(colonneMapper.toEntity(colonneDTO)).map(colonneMapper::toDto);
    }

    @Override
    public Mono<ColonneDTO> update(ColonneDTO colonneDTO) {
        LOG.debug("Request to update Colonne : {}", colonneDTO);
        return colonneRepository.save(colonneMapper.toEntity(colonneDTO)).map(colonneMapper::toDto);
    }

    @Override
    public Mono<ColonneDTO> partialUpdate(ColonneDTO colonneDTO) {
        LOG.debug("Request to partially update Colonne : {}", colonneDTO);

        return colonneRepository
            .findById(colonneDTO.getId())
            .map(existingColonne -> {
                colonneMapper.partialUpdate(existingColonne, colonneDTO);

                return existingColonne;
            })
            .flatMap(colonneRepository::save)
            .map(colonneMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Flux<ColonneDTO> findAll() {
        LOG.debug("Request to get all Colonnes");
        return colonneRepository.findAll().map(colonneMapper::toDto);
    }

    public Mono<Long> countAll() {
        return colonneRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public Mono<ColonneDTO> findOne(Long id) {
        LOG.debug("Request to get Colonne : {}", id);
        return colonneRepository.findById(id).map(colonneMapper::toDto);
    }

    @Override
    public Mono<Void> delete(Long id) {
        LOG.debug("Request to delete Colonne : {}", id);
        return colonneRepository.deleteById(id);
    }
}
