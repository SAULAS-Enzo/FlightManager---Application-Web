package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

/**
 * Représente une fiche de l'encyclopédie.
 */
@Entity
@Table(name = "fiche")
public class Fiche {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idFiche;

    @Column(nullable = false)
    private String titre;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column
    private String logoUrl;

    @Column(nullable = false)
    private String cheminPDF;

    @Column(nullable = false)
    private LocalDate dateAjout = LocalDate.now();

    @Column(nullable = false)
    private boolean publique;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    @JsonIgnoreProperties({"fiches", "motDePasse", "adresseMail"})
    private Utilisateur auteur;

    public Fiche(){}

    public Fiche(Utilisateur auteur, String titre, String description, String logoUrl, String cheminPDF,
            LocalDate dateAjout) {
        this(auteur, titre, description, logoUrl, cheminPDF, dateAjout, false);
    }

    public Fiche(Utilisateur auteur, String titre, String description, String logoUrl, String cheminPDF,
            LocalDate dateAjout, boolean publique) {
        this.auteur = auteur;
        this.titre = titre;
        this.description = description;
        this.logoUrl = logoUrl;
        this.cheminPDF = cheminPDF;
        this.dateAjout = (dateAjout != null) ? dateAjout : LocalDate.now();
        this.publique = publique;
    }

    @PrePersist
    protected void appliquerDateParDefaut() {
        if (this.dateAjout == null) {
            this.dateAjout = LocalDate.now();
        }
    }

    public boolean estPublique() {
        return this.publique;
    }

    public void changerVisibilite(boolean visibilite) {
        this.publique = visibilite;
    }

    public Long getIdFiche() {
        return idFiche;
    }

    public String getTitre() {
        return titre;
    }

    public String getDescription() {
        return description;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public String getCheminPDF() {
        return cheminPDF;
    }

    public LocalDate getDateAjout() {
        return dateAjout;
    }

    public boolean isPublique() {
        return publique;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public void setCheminPDF(String cheminPDF) {
        this.cheminPDF = cheminPDF;
    }

    public void setDateAjout(LocalDate dateAjout) {
        this.dateAjout = dateAjout;
    }

    public void setPublique(boolean publique) {
        this.publique = publique;
    }

    public void setAuteur(Utilisateur auteur) {
        this.auteur = auteur;
    }



}
