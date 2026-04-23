package fr.esgi.kanban.app.domain;

import static fr.esgi.kanban.app.domain.ProjetTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.app.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ProjetTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Projet.class);
        Projet projet1 = getProjetSample1();
        Projet projet2 = new Projet();
        assertThat(projet1).isNotEqualTo(projet2);

        projet2.setId(projet1.getId());
        assertThat(projet1).isEqualTo(projet2);

        projet2 = getProjetSample2();
        assertThat(projet1).isNotEqualTo(projet2);
    }
}
