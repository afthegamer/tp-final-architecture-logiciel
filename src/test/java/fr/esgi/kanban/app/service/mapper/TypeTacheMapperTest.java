package fr.esgi.kanban.app.service.mapper;

import static fr.esgi.kanban.app.domain.TypeTacheAsserts.*;
import static fr.esgi.kanban.app.domain.TypeTacheTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TypeTacheMapperTest {

    private TypeTacheMapper typeTacheMapper;

    @BeforeEach
    void setUp() {
        typeTacheMapper = new TypeTacheMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getTypeTacheSample1();
        var actual = typeTacheMapper.toEntity(typeTacheMapper.toDto(expected));
        assertTypeTacheAllPropertiesEquals(expected, actual);
    }
}
