package fr.univ.orleans.saulas.flightmanager.utilisateur.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Représente un utilisateur de l'application dans la base de données.
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * Constructeur sans argument requis par JPA.
     */
    public Utilisateur() {
    }

    @Column(nullable = false, unique = true)
    private String nomUtilisateur;

    @Column(nullable = false, unique = true)
    private String adresseMail;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String motDePasse;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private final Date dateCreationCompte = new Date();

    @JsonIgnore
    @OneToMany(mappedBy = "auteur")
    private List<Fiche> fiches = new ArrayList<>();

    /**
     * Associe une fiche à cet utilisateur et synchronise la relation bidirectionnelle.
     *
     * @param fiche la fiche à ajouter (ignorée si {@code null})
     */
    public void ajouterFiche(Fiche fiche) {
        if (fiche == null) {
            return;
        }
        if (!this.fiches.contains(fiche)) {
            this.fiches.add(fiche);
        }
        fiche.setAuteur(this);
    }

    /**
     * Retire une fiche de la liste de cet utilisateur et dissocie l'auteur si nécessaire.
     *
     * @param fiche la fiche à retirer (ignorée si {@code null})
     */
    public void supprimerFiche(Fiche fiche) {
        if (fiche == null) {
            return;
        }
        if (this.fiches.remove(fiche) && fiche.getAuteur() == this) {
            fiche.setAuteur(null);
        }
    }

    /**
     * Retourne l'identifiant technique unique de l'utilisateur.
     *
     * @return l'identifiant de l'utilisateur
     */
    public Long getId() {
        return id;
    }

    /**
     * Retourne le nom d'utilisateur (identifiant de connexion).
     *
     * @return le nom d'utilisateur
     */
    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    /**
     * Retourne l'adresse e-mail de l'utilisateur.
     *
     * @return l'adresse e-mail
     */
    public String getAdresseMail() {
        return adresseMail;
    }

    /**
     * Retourne le mot de passe chiffré de l'utilisateur.
     *
     * @return le hash du mot de passe
     */
    public String getMotDePasse() {
        return motDePasse;
    }

    /**
     * Retourne la liste des fiches créées par cet utilisateur.
     *
     * @return la liste des fiches de l'utilisateur
     */
    public List<Fiche> getFiches() {
        return fiches;
    }

    /**
     * Définit le nom d'utilisateur.
     *
     * @param nomUtilisateur le nouveau nom d'utilisateur
     */
    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    /**
     * Définit l'adresse e-mail de l'utilisateur.
     *
     * @param adresseMail la nouvelle adresse e-mail
     */
    public void setAdresseMail(String adresseMail) {
        this.adresseMail = adresseMail;
    }

    /**
     * Définit le mot de passe chiffré de l'utilisateur.
     *
     * @param motDePasse le nouveau hash de mot de passe
     */
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    /**
     * Remplace la liste des fiches associées à l'utilisateur.
     *
     * @param fiches la nouvelle liste de fiches
     */
    public void setFiches(List<Fiche> fiches) {
        this.fiches = fiches;
    }

    /**
     * Retourne la date de création du compte
     * @return Date
     */
    public Date getDateCreationCompte() {
        return this.dateCreationCompte;
    }

}
