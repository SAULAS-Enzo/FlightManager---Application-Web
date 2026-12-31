package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;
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

    /**
     * Constructeur sans argument requis par JPA.
     */
    public Fiche() {
    }

    /**
     * Construit une nouvelle fiche privée par défaut.
     *
     * @param auteur      l'utilisateur auteur de la fiche
     * @param titre       le titre de la fiche
     * @param description la description détaillée de la fiche
     * @param logoUrl     l'URL du logo ou de l'image d'aperçu
     * @param cheminPDF   le chemin vers le fichier PDF associé
     * @param dateAjout   la date d'ajout de la fiche
     */
    public Fiche(Utilisateur auteur, String titre, String description, String logoUrl, String cheminPDF,
            LocalDate dateAjout) {
        this(auteur, titre, description, logoUrl, cheminPDF, dateAjout, false);
    }

    /**
     * Construit une nouvelle fiche en précisant explicitement sa visibilité.
     *
     * @param auteur      l'utilisateur auteur de la fiche
     * @param titre       le titre de la fiche
     * @param description la description détaillée de la fiche
     * @param logoUrl     l'URL du logo ou de l'image d'aperçu
     * @param cheminPDF   le chemin vers le fichier PDF associé
     * @param dateAjout   la date d'ajout (utilise la date du jour si {@code null})
     * @param publique    {@code true} si la fiche est publique, {@code false} si privée
     */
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

    /**
     * Initialise automatiquement la date d'ajout à la date courante avant l'insertion en base si elle est absente.
     */
    @PrePersist
    protected void appliquerDateParDefaut() {
        if (this.dateAjout == null) {
            this.dateAjout = LocalDate.now();
        }
    }

    /**
     * Indique si la fiche est consultable publiquement.
     *
     * @return {@code true} si la fiche est publique, {@code false} sinon
     */
    public boolean estPublique() {
        return this.publique;
    }

    /**
     * Modifie la visibilité publique ou privée de la fiche.
     *
     * @param visibilite {@code true} pour rendre la fiche publique, {@code false} pour la rendre privée
     */
    public void changerVisibilite(boolean visibilite) {
        this.publique = visibilite;
    }

    /**
     * Retourne l'identifiant unique de la fiche.
     *
     * @return l'identifiant de la fiche
     */
    public Long getIdFiche() {
        return idFiche;
    }

    /**
     * Retourne le titre de la fiche.
     *
     * @return le titre de la fiche
     */
    public String getTitre() {
        return titre;
    }

    /**
     * Retourne la description de la fiche.
     *
     * @return la description de la fiche
     */
    public String getDescription() {
        return description;
    }

    /**
     * Retourne l'URL du logo associé à la fiche.
     *
     * @return l'URL du logo, ou {@code null} si aucun logo n'est défini
     */
    public String getLogoUrl() {
        return logoUrl;
    }

    /**
     * Retourne le chemin vers le fichier PDF de la fiche.
     *
     * @return le chemin du PDF
     */
    public String getCheminPDF() {
        return cheminPDF;
    }

    /**
     * Retourne la date d'ajout de la fiche.
     *
     * @return la date d'ajout
     */
    public LocalDate getDateAjout() {
        return dateAjout;
    }

    /**
     * Indique si la fiche est publique (accesseur standard JavaBean).
     *
     * @return {@code true} si la fiche est publique, {@code false} sinon
     */
    public boolean isPublique() {
        return publique;
    }

    /**
     * Retourne l'utilisateur auteur de la fiche.
     *
     * @return l'auteur de la fiche
     */
    public Utilisateur getAuteur() {
        return auteur;
    }

    /**
     * Définit le titre de la fiche.
     *
     * @param titre le nouveau titre
     */
    public void setTitre(String titre) {
        this.titre = titre;
    }

    /**
     * Définit la description de la fiche.
     *
     * @param description la nouvelle description
     */
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Définit l'URL du logo associé à la fiche.
     *
     * @param logoUrl la nouvelle URL du logo
     */
    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    /**
     * Définit le chemin du fichier PDF de la fiche.
     *
     * @param cheminPDF le nouveau chemin du PDF
     */
    public void setCheminPDF(String cheminPDF) {
        this.cheminPDF = cheminPDF;
    }

    /**
     * Définit la date d'ajout de la fiche.
     *
     * @param dateAjout la nouvelle date d'ajout
     */
    public void setDateAjout(LocalDate dateAjout) {
        this.dateAjout = dateAjout;
    }

    /**
     * Définit la visibilité publique ou privée de la fiche.
     *
     * @param publique {@code true} pour publique, {@code false} pour privée
     */
    public void setPublique(boolean publique) {
        this.publique = publique;
    }

    /**
     * Définit l'utilisateur auteur de la fiche.
     *
     * @param auteur le nouvel auteur
     */
    public void setAuteur(Utilisateur auteur) {
        this.auteur = auteur;
    }


    @Override
    public String toString() {
        return "[<" + this.idFiche + "> titre : " + this.titre + ", description : " + this.description + ", logoURL : " + this.logoUrl + ", chemins du PDF : " + this.cheminPDF + ", ajouté le " + this.dateAjout + ", est publique :" + this.estPublique();
    }

}
