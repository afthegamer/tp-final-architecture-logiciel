package fr.esgi.kanban.app.domain;

import static fr.esgi.kanban.app.domain.DeveloppeurTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.app.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DeveloppeurTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Developpeur.class);
        Developpeur developpeur1 = getDeveloppeurSample1();
        Developpeur developpeur2 = new Developpeur();
        assertThat(developpeur1).isNotEqualTo(developpeur2);

        developpeur2.setId(developpeur1.getId());
        assertThat(developpeur1).isEqualTo(developpeur2);

        developpeur2 = getDeveloppeurSample2();
        assertThat(developpeur1).isNotEqualTo(developpeur2);
    }
}
