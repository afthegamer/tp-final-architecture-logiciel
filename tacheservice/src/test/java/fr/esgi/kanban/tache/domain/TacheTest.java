package fr.esgi.kanban.tache.domain;

import static fr.esgi.kanban.tache.domain.ColonneTestSamples.*;
import static fr.esgi.kanban.tache.domain.TacheTestSamples.*;
import static fr.esgi.kanban.tache.domain.TypeTacheTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.tache.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class TacheTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Tache.class);
        Tache tache1 = getTacheSample1();
        Tache tache2 = new Tache();
        assertThat(tache1).isNotEqualTo(tache2);

        tache2.setId(tache1.getId());
        assertThat(tache1).isEqualTo(tache2);

        tache2 = getTacheSample2();
        assertThat(tache1).isNotEqualTo(tache2);
    }

    @Test
    void typeTacheTest() {
        Tache tache = getTacheRandomSampleGenerator();
        TypeTache typeTacheBack = getTypeTacheRandomSampleGenerator();

        tache.setTypeTache(typeTacheBack);
        assertThat(tache.getTypeTache()).isEqualTo(typeTacheBack);

        tache.typeTache(null);
        assertThat(tache.getTypeTache()).isNull();
    }

    @Test
    void colonneTest() {
        Tache tache = getTacheRandomSampleGenerator();
        Colonne colonneBack = getColonneRandomSampleGenerator();

        tache.setColonne(colonneBack);
        assertThat(tache.getColonne()).isEqualTo(colonneBack);

        tache.colonne(null);
        assertThat(tache.getColonne()).isNull();
    }
}
