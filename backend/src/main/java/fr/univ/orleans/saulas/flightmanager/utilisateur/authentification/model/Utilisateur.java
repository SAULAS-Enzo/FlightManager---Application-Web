package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model;

import java.util.ArrayList;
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

    public Utilisateur() {
    }

    @Column(nullable = false, unique = true)
    private String nomUtilisateur;

    @Column(nullable = false, unique = true)
    private String adresseMail;

    @Column(nullable = false)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String motDePasse;

    @JsonIgnore
    @OneToMany(mappedBy = "auteur")
    private List<Fiche> fiches = new ArrayList<>();

    public void ajouterFiche(Fiche fiche) {
        if (fiche == null) {
            return;
        }
        if (!this.fiches.contains(fiche)) {
            this.fiches.add(fiche);
        }
        fiche.setAuteur(this);
    }

    public void supprimerFiche(Fiche fiche) {
        if (fiche == null) {
            return;
        }
        if (this.fiches.remove(fiche) && fiche.getAuteur() == this) {
            fiche.setAuteur(null);
        }
    }

    @Deprecated
    public void supprimerFicher(Fiche fiche) {
        supprimerFiche(fiche);
    }

    public Long getId() {
        return id;
    }

    public String getNomUtilisateur() {
        return nomUtilisateur;
    }

    public String getAdresseMail() {
        return adresseMail;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public List<Fiche> getFiches() {
        return fiches;
    }

    public void setNomUtilisateur(String nomUtilisateur) {
        this.nomUtilisateur = nomUtilisateur;
    }

    public void setAdresseMail(String adresseMail) {
        this.adresseMail = adresseMail;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public void setFiches(List<Fiche> fiches) {
        this.fiches = fiches;
    }


}
