package fr.esgi.kanban.app.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link fr.esgi.kanban.app.domain.Developpeur} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class DeveloppeurDTO implements Serializable {

    private Long id;

    @NotNull(message = "must not be null")
    private String prenom;

    @NotNull(message = "must not be null")
    private String nom;

    @NotNull(message = "must not be null")
    private String email;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof DeveloppeurDTO)) {
            return false;
        }

        DeveloppeurDTO developpeurDTO = (DeveloppeurDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, developpeurDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "DeveloppeurDTO{" +
            "id=" + getId() +
            ", prenom='" + getPrenom() + "'" +
            ", nom='" + getNom() + "'" +
            ", email='" + getEmail() + "'" +
            "}";
    }
}
