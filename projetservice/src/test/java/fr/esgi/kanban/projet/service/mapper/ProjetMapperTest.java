package fr.esgi.kanban.projet.service.mapper;

import static fr.esgi.kanban.projet.domain.ProjetAsserts.*;
import static fr.esgi.kanban.projet.domain.ProjetTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProjetMapperTest {

    private ProjetMapper projetMapper;

    @BeforeEach
    void setUp() {
        projetMapper = new ProjetMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getProjetSample1();
        var actual = projetMapper.toEntity(projetMapper.toDto(expected));
        assertProjetAllPropertiesEquals(expected, actual);
    }
}
