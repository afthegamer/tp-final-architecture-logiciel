package fr.esgi.kanban.app.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link fr.esgi.kanban.app.domain.TypeTache} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TypeTacheDTO implements Serializable {

    private Long id;

    @NotNull(message = "must not be null")
    private String nom;

    @NotNull(message = "must not be null")
    private String couleur;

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

    public String getCouleur() {
        return couleur;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TypeTacheDTO)) {
            return false;
        }

        TypeTacheDTO typeTacheDTO = (TypeTacheDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, typeTacheDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TypeTacheDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", couleur='" + getCouleur() + "'" +
            "}";
    }
}
