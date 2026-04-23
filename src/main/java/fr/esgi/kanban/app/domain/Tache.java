package fr.esgi.kanban.app.domain;

import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Tache.
 */
@Table("tache")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tache implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("intitule")
    private String intitule;

    @NotNull(message = "must not be null")
    @Column("date_creation")
    private LocalDate dateCreation;

    @NotNull(message = "must not be null")
    @Min(value = 5)
    @Max(value = 20)
    @Column("nb_heures_estimees")
    private Integer nbHeuresEstimees;

    @Column("nb_heures_reelles")
    private Integer nbHeuresReelles;

    @Column("developpeur_id")
    private Long developpeurId;

    @Column("projet_id")
    private Long projetId;

    @org.springframework.data.annotation.Transient
    private TypeTache typeTache;

    @org.springframework.data.annotation.Transient
    private Colonne colonne;

    @Column("type_tache_id")
    private Long typeTacheId;

    @Column("colonne_id")
    private Long colonneId;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Tache id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getIntitule() {
        return this.intitule;
    }

    public Tache intitule(String intitule) {
        this.setIntitule(intitule);
        return this;
    }

    public void setIntitule(String intitule) {
        this.intitule = intitule;
    }

    public LocalDate getDateCreation() {
        return this.dateCreation;
    }

    public Tache dateCreation(LocalDate dateCreation) {
        this.setDateCreation(dateCreation);
        return this;
    }

    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Integer getNbHeuresEstimees() {
        return this.nbHeuresEstimees;
    }

    public Tache nbHeuresEstimees(Integer nbHeuresEstimees) {
        this.setNbHeuresEstimees(nbHeuresEstimees);
        return this;
    }

    public void setNbHeuresEstimees(Integer nbHeuresEstimees) {
        this.nbHeuresEstimees = nbHeuresEstimees;
    }

    public Integer getNbHeuresReelles() {
        return this.nbHeuresReelles;
    }

    public Tache nbHeuresReelles(Integer nbHeuresReelles) {
        this.setNbHeuresReelles(nbHeuresReelles);
        return this;
    }

    public void setNbHeuresReelles(Integer nbHeuresReelles) {
        this.nbHeuresReelles = nbHeuresReelles;
    }

    public Long getDeveloppeurId() {
        return this.developpeurId;
    }

    public Tache developpeurId(Long developpeurId) {
        this.setDeveloppeurId(developpeurId);
        return this;
    }

    public void setDeveloppeurId(Long developpeurId) {
        this.developpeurId = developpeurId;
    }

    public Long getProjetId() {
        return this.projetId;
    }

    public Tache projetId(Long projetId) {
        this.setProjetId(projetId);
        return this;
    }

    public void setProjetId(Long projetId) {
        this.projetId = projetId;
    }

    public TypeTache getTypeTache() {
        return this.typeTache;
    }

    public void setTypeTache(TypeTache typeTache) {
        this.typeTache = typeTache;
        this.typeTacheId = typeTache != null ? typeTache.getId() : null;
    }

    public Tache typeTache(TypeTache typeTache) {
        this.setTypeTache(typeTache);
        return this;
    }

    public Colonne getColonne() {
        return this.colonne;
    }

    public void setColonne(Colonne colonne) {
        this.colonne = colonne;
        this.colonneId = colonne != null ? colonne.getId() : null;
    }

    public Tache colonne(Colonne colonne) {
        this.setColonne(colonne);
        return this;
    }

    public Long getTypeTacheId() {
        return this.typeTacheId;
    }

    public void setTypeTacheId(Long typeTache) {
        this.typeTacheId = typeTache;
    }

    public Long getColonneId() {
        return this.colonneId;
    }

    public void setColonneId(Long colonne) {
        this.colonneId = colonne;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tache)) {
            return false;
        }
        return getId() != null && getId().equals(((Tache) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Tache{" +
            "id=" + getId() +
            ", intitule='" + getIntitule() + "'" +
            ", dateCreation='" + getDateCreation() + "'" +
            ", nbHeuresEstimees=" + getNbHeuresEstimees() +
            ", nbHeuresReelles=" + getNbHeuresReelles() +
            ", developpeurId=" + getDeveloppeurId() +
            ", projetId=" + getProjetId() +
            "}";
    }
}
