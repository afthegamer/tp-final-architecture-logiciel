package fr.esgi.kanban.tache.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * A Tache.
 */
@Entity
@Table(name = "tache")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Tache implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "intitule", nullable = false)
    private String intitule;

    @NotNull
    @Column(name = "date_creation", nullable = false)
    private LocalDate dateCreation;

    @NotNull
    @Min(value = 5)
    @Max(value = 20)
    @Column(name = "nb_heures_estimees", nullable = false)
    private Integer nbHeuresEstimees;

    @Column(name = "nb_heures_reelles")
    private Integer nbHeuresReelles;

    @Column(name = "developpeur_id")
    private Long developpeurId;

    @Column(name = "projet_id")
    private Long projetId;

    @ManyToOne(fetch = FetchType.LAZY)
    private TypeTache typeTache;

    @ManyToOne(fetch = FetchType.LAZY)
    private Colonne colonne;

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
    }

    public Tache colonne(Colonne colonne) {
        this.setColonne(colonne);
        return this;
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
