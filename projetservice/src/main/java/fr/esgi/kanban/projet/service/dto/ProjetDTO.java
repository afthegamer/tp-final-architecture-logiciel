package fr.esgi.kanban.projet.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link fr.esgi.kanban.projet.domain.Projet} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProjetDTO implements Serializable {

    private Long id;

    @NotNull
    private String nom;

    @NotNull
    @Pattern(regexp = "^[A-Z]{2}-\\d{3}$")
    private String code;

    @NotNull
    private LocalDate dateHeureCreation;

    @NotNull
    private LocalDate dateHeureLivraison;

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

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getDateHeureCreation() {
        return dateHeureCreation;
    }

    public void setDateHeureCreation(LocalDate dateHeureCreation) {
        this.dateHeureCreation = dateHeureCreation;
    }

    public LocalDate getDateHeureLivraison() {
        return dateHeureLivraison;
    }

    public void setDateHeureLivraison(LocalDate dateHeureLivraison) {
        this.dateHeureLivraison = dateHeureLivraison;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProjetDTO)) {
            return false;
        }

        ProjetDTO projetDTO = (ProjetDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, projetDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProjetDTO{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", code='" + getCode() + "'" +
            ", dateHeureCreation='" + getDateHeureCreation() + "'" +
            ", dateHeureLivraison='" + getDateHeureLivraison() + "'" +
            "}";
    }
}
