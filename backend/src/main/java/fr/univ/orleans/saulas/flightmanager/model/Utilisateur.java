package fr.univ.orleans.saulas.flightmanager.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Représente un utilisateur de l'application dans la base de données.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "utilisateur")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Setter(AccessLevel.NONE)
    private Long id;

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
}
