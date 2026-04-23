package fr.esgi.kanban.app.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link fr.esgi.kanban.app.domain.Tache} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class TacheDTO implements Serializable {

    private Long id;

    @NotNull(message = "must not be null")
    private String intitule;

    @NotNull(message = "must not be null")
    private LocalDate dateCreation;

    @NotNull(message = "must not be null")
    @Min(value = 5)
    @Max(value = 20)
    private Integer nbHeuresEstimees;

    private Integer nbHeuresReelles;

    private Long developpeurId;

    private Long projetId;

    private TypeTacheDTO typeTache;

    private ColonneDTO colonne;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIntitule() {
        return intitule;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public LocalDate getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Integer getNbHeuresEstimees() {
        return nbHeuresEstimees;
    }

    public void setNbHeuresEstimees(Integer nbHeuresEstimees) {
        this.nbHeuresEstimees = nbHeuresEstimees;
    }

    public Integer getNbHeuresReelles() {
        return nbHeuresReelles;
    }

    public void setNbHeuresReelles(Integer nbHeuresReelles) {
        this.nbHeuresReelles = nbHeuresReelles;
    }

    public Long getDeveloppeurId() {
        return developpeurId;
    }

    public void setDeveloppeurId(Long developpeurId) {
        this.developpeurId = developpeurId;
    }

    public Long getProjetId() {
        return projetId;
    }

    public void setProjetId(Long projetId) {
        this.projetId = projetId;
    }

    public TypeTacheDTO getTypeTache() {
        return typeTache;
    }

    public void setTypeTache(TypeTacheDTO typeTache) {
        this.typeTache = typeTache;
    }

    public ColonneDTO getColonne() {
        return colonne;
    }

    public void setColonne(ColonneDTO colonne) {
        this.colonne = colonne;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof TacheDTO)) {
            return false;
        }

        TacheDTO tacheDTO = (TacheDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, tacheDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "TacheDTO{" +
            "id=" + getId() +
            ", intitule='" + getIntitule() + "'" +
            ", dateCreation='" + getDateCreation() + "'" +
            ", nbHeuresEstimees=" + getNbHeuresEstimees() +
            ", nbHeuresReelles=" + getNbHeuresReelles() +
            ", developpeurId=" + getDeveloppeurId() +
            ", projetId=" + getProjetId() +
            ", typeTache=" + getTypeTache() +
            ", colonne=" + getColonne() +
            "}";
    }
}
