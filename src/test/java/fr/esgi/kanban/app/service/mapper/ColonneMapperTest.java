package fr.esgi.kanban.app.service.mapper;

import static fr.esgi.kanban.app.domain.ColonneAsserts.*;
import static fr.esgi.kanban.app.domain.ColonneTestSamples.*;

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
