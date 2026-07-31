package fr.esgi.kanban.tache.domain;

import static fr.esgi.kanban.tache.domain.TypeTacheTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.tache.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TypeTacheTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(TypeTache.class);
        TypeTache typeTache1 = getTypeTacheSample1();
        TypeTache typeTache2 = new TypeTache();
        assertThat(typeTache1).isNotEqualTo(typeTache2);

        typeTache2.setId(typeTache1.getId());
        assertThat(typeTache1).isEqualTo(typeTache2);

        typeTache2 = getTypeTacheSample2();
        assertThat(typeTache1).isNotEqualTo(typeTache2);
    }
}
