package fr.univ.orleans.saulas.flightmanager.utilisateur.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Entité JPA représentant un compte utilisateur enregistré dans la table {@code utilisateur}.
 * <p>
 * Par mesure de sécurité, le champ {@code motDePasse} est annoté en {@link JsonProperty.Access#WRITE_ONLY}
 * afin que l'empreinte BCrypt ne soit jamais sérialisée dans les réponses JSON de l'API REST.
 * </p>
 */
@Entity
@Table(name = "utilisateur")
public class Utilisateur {

    /** Identifiant primaire auto-généré de l'utilisateur. */
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    /**
     * Constructeur sans argument requis par la spécification JPA / Hibernate.
     */
    public Utilisateur() {
    }

    /** Pseudonyme unique servant d'identifiant de connexion. */
    @Column(nullable = false, unique = true)
    private String nomUtilisateur;

    /** Adresse e-mail unique associée au compte utilisateur. */
    @Column(nullable = false, unique = true)
    private String adresseMail;

    /** Empreinte BCrypt du mot de passe (exclue de toute sérialisation JSON sortante). */
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String motDePasse;

    /** Horodatage de création du compte utilisateur (lecture seule côté API). */
    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private final Date dateCreationCompte = new Date();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;

    /** Liste des fiches encyclopédiques rédigées par cet utilisateur. */
    @JsonIgnore
    @OneToMany(mappedBy = "auteur")
    private List<Fiche> fiches = new ArrayList<>();

    /**
     * Associe une fiche à cet utilisateur et synchronise la relation bidirectionnelle.
     *
     * @param fiche la fiche à ajouter (ignorée si {@code null})
     */
    public void ajouterFiche(final Fiche fiche) {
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
    public void supprimerFiche(final Fiche fiche) {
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
     * @return l'identifiant primaire de l'utilisateur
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
     * Retourne l'empreinte BCrypt du mot de passe de l'utilisateur.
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
    public void setNomUtilisateur(final String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    /**
     * Définit l'adresse e-mail de l'utilisateur.
     *
     * @param adresseMail la nouvelle adresse e-mail
     */
    public void setAdresseMail(final String adresseMail) {
        this.adresseMail = adresseMail;
    }

    /**
     * Définit l'empreinte chiffrée (BCrypt) du mot de passe de l'utilisateur.
     *
     * @param motDePasse le nouveau hash de mot de passe
     */
    public void setMotDePasse(final String motDePasse) {
        this.motDePasse = motDePasse;
    }

    /**
     * Remplace la liste des fiches associées à l'utilisateur.
     *
     * @param fiches la nouvelle liste de fiches
     */
    public void setFiches(final List<Fiche> fiches) {
        this.fiches = fiches;
    }

    /**
     * Retourne la date et l'heure de création du compte utilisateur.
     *
     * @return la {@link Date} de création du compte
     */
    public Date getDateCreationCompte() {
        return this.dateCreationCompte;
    }

    public Role getRole(){
        return this.role;
    }
}
