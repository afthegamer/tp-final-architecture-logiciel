package fr.esgi.kanban.app.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link fr.esgi.kanban.app.domain.Colonne} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ColonneDTO implements Serializable {

    private Long id;

    @NotNull(message = "must not be null")
    private String nom;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ColonneDTO)) {
            return false;
        }

        ColonneDTO colonneDTO = (ColonneDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, colonneDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ColonneDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            "}";
    }
}
