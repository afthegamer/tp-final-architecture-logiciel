package fr.esgi.kanban.developpeur.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import fr.esgi.kanban.developpeur.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class DeveloppeurDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(DeveloppeurDTO.class);
        DeveloppeurDTO developpeurDTO1 = new DeveloppeurDTO();
        developpeurDTO1.setId(1L);
        DeveloppeurDTO developpeurDTO2 = new DeveloppeurDTO();
        assertThat(developpeurDTO1).isNotEqualTo(developpeurDTO2);
        developpeurDTO2.setId(developpeurDTO1.getId());
        assertThat(developpeurDTO1).isEqualTo(developpeurDTO2);
        developpeurDTO2.setId(2L);
        assertThat(developpeurDTO1).isNotEqualTo(developpeurDTO2);
        developpeurDTO1.setId(null);
        assertThat(developpeurDTO1).isNotEqualTo(developpeurDTO2);
    }
}
