package fr.esgi.kanban.tache.domain;

import static fr.esgi.kanban.tache.domain.ColonneTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.tache.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ColonneTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Colonne.class);
        Colonne colonne1 = getColonneSample1();
        Colonne colonne2 = new Colonne();
        assertThat(colonne1).isNotEqualTo(colonne2);

        colonne2.setId(colonne1.getId());
        assertThat(colonne1).isEqualTo(colonne2);

        colonne2 = getColonneSample2();
        assertThat(colonne1).isNotEqualTo(colonne2);
    }
}
