package fr.esgi.kanban.tache.service.mapper;

import static fr.esgi.kanban.tache.domain.ColonneAsserts.*;
import static fr.esgi.kanban.tache.domain.ColonneTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ColonneMapperTest {

    private ColonneMapper colonneMapper;

    @BeforeEach
    void setUp() {
        colonneMapper = new ColonneMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getColonneSample1();
        var actual = colonneMapper.toEntity(colonneMapper.toDto(expected));
        assertColonneAllPropertiesEquals(expected, actual);
    }
}
