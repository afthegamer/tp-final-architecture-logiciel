package fr.esgi.kanban.developpeur.service.mapper;

import static fr.esgi.kanban.developpeur.domain.DeveloppeurAsserts.*;
import static fr.esgi.kanban.developpeur.domain.DeveloppeurTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeveloppeurMapperTest {

    private DeveloppeurMapper developpeurMapper;

    @BeforeEach
    void setUp() {
        developpeurMapper = new DeveloppeurMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getDeveloppeurSample1();
        var actual = developpeurMapper.toEntity(developpeurMapper.toDto(expected));
        assertDeveloppeurAllPropertiesEquals(expected, actual);
    }
}
