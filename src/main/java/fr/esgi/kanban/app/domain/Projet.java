package fr.esgi.kanban.app.domain;

import jakarta.validation.constraints.*;
import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * A Projet.
 */
@Table("projet")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Projet implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Id
    @Column("id")
    private Long id;

    @NotNull(message = "must not be null")
    @Column("nom")
    private String nom;

    @NotNull(message = "must not be null")
    @Pattern(regexp = "^[A-Z]{2}-\\d{3}$")
    @Column("code")
    private String code;

    @NotNull(message = "must not be null")
    @Column("date_heure_creation")
    private LocalDate dateHeureCreation;

    @NotNull(message = "must not be null")
    @Column("date_heure_livraison")
    private LocalDate dateHeureLivraison;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Projet id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return this.nom;
    }

    public Projet nom(String nom) {
        this.setNom(nom);
        return this;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getCode() {
        return this.code;
    }

    public Projet code(String code) {
        this.setCode(code);
        return this;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getDateHeureCreation() {
        return this.dateHeureCreation;
    }

    public Projet dateHeureCreation(LocalDate dateHeureCreation) {
        this.setDateHeureCreation(dateHeureCreation);
        return this;
    }

    public void setDateHeureCreation(LocalDate dateHeureCreation) {
        this.dateHeureCreation = dateHeureCreation;
    }

    public LocalDate getDateHeureLivraison() {
        return this.dateHeureLivraison;
    }

    public Projet dateHeureLivraison(LocalDate dateHeureLivraison) {
        this.setDateHeureLivraison(dateHeureLivraison);
        return this;
    }

    public void setDateHeureLivraison(LocalDate dateHeureLivraison) {
        this.dateHeureLivraison = dateHeureLivraison;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Projet)) {
            return false;
        }
        return getId() != null && getId().equals(((Projet) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Projet{" +
            "id=" + getId() +
            ", nom='" + getNom() + "'" +
            ", code='" + getCode() + "'" +
            ", dateHeureCreation='" + getDateHeureCreation() + "'" +
            ", dateHeureLivraison='" + getDateHeureLivraison() + "'" +
            "}";
    }
}
