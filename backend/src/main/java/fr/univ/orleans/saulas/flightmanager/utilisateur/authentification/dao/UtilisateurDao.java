package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

/**
 * Référentiel Spring Data JPA pour l'accès aux entités {@link Utilisateur} en base de données.
 */
public interface UtilisateurDao extends JpaRepository<Utilisateur, Long> {

    /**
     * Recherche un utilisateur à partir de son nom d'utilisateur unique.
     *
     * @param nom le nom d'utilisateur recherché
     * @return un {@link Optional} contenant l'utilisateur s'il existe
     */
    Optional<Utilisateur> findByNomUtilisateur(String nom);

    /**
     * Recherche un utilisateur à partir de son adresse e-mail unique.
     *
     * @param adresseMail l'adresse e-mail recherchée
     * @return un {@link Optional} contenant l'utilisateur s'il existe
     */
    Optional<Utilisateur> findByAdresseMail(String adresseMail);

}
