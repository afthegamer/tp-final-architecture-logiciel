package fr.esgi.kanban.tache.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.tache.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ColonneDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ColonneDTO.class);
        ColonneDTO colonneDTO1 = new ColonneDTO();
        colonneDTO1.setId(1L);
        ColonneDTO colonneDTO2 = new ColonneDTO();
        assertThat(colonneDTO1).isNotEqualTo(colonneDTO2);
        colonneDTO2.setId(colonneDTO1.getId());
        assertThat(colonneDTO1).isEqualTo(colonneDTO2);
        colonneDTO2.setId(2L);
        assertThat(colonneDTO1).isNotEqualTo(colonneDTO2);
        colonneDTO1.setId(null);
        assertThat(colonneDTO1).isNotEqualTo(colonneDTO2);
    }
}
