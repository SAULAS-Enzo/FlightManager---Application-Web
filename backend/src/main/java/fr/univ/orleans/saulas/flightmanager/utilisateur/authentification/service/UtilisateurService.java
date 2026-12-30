package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service;

import java.util.Optional;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import fr.univ.orleans.saulas.flightmanager.utilisateur.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;

/**
 * Service métier de gestion des comptes utilisateurs et d'intégration avec {@link UserDetailsService}
 * pour l'authentification Spring Security.
 */
@Service
@Transactional(readOnly = true)
public class UtilisateurService implements UserDetailsService {

    private final UtilisateurDao dao;

    /**
     * Construit le service utilisateur avec son référentiel de persistance.
     *
     * @param dao le référentiel JPA des utilisateurs
     */
    public UtilisateurService(UtilisateurDao dao) {
        this.dao = dao;
    }

    /**
     * Charge les informations d'authentification Spring Security d'un utilisateur à partir de son nom.
     *
     * @param nom le nom d'utilisateur recherché
     * @return l'objet {@link UserDetails} correspondant à l'utilisateur
     * @throws UsernameNotFoundException si aucun utilisateur ne correspond au nom fourni
     */
    @Override
    public UserDetails loadUserByUsername(String nom) throws UsernameNotFoundException {
        Utilisateur utilisateur = dao.findByNomUtilisateur(nom)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable."));

        return User.builder()
            .username(utilisateur.getNomUtilisateur())
            .password(utilisateur.getMotDePasse())
            .roles(utilisateur.getRole().name()) // Spring préfixe automatiquement en "ROLE_USER" ou "ROLE_ADMIN"
            .build();
    }

    /**
     * Recherche un utilisateur par son nom d'utilisateur.
     *
     * @param nomUtilisateur le nom d'utilisateur recherché
     * @return un {@link Optional} contenant l'utilisateur s'il existe
     */
    public Optional<Utilisateur> findByNomUtilisateur(String nomUtilisateur) {
        return dao.findByNomUtilisateur(nomUtilisateur);
    }

    /**
     * Recherche un utilisateur par son adresse e-mail.
     *
     * @param adresseMail l'adresse e-mail recherchée
     * @return un {@link Optional} contenant l'utilisateur s'il existe
     */
    public Optional<Utilisateur> findByAdresseMail(String adresseMail) {
        return dao.findByAdresseMail(adresseMail);
    }

    /**
     * Recherche un utilisateur par son identifiant unique.
     *
     * @param id l'identifiant de l'utilisateur
     * @return un {@link Optional} contenant l'utilisateur s'il existe
     */
    public Optional<Utilisateur> findById(Long id) {
        return dao.findById(id);
    }

    /**
     * Crée et persiste un nouvel utilisateur en base de données.
     *
     * @param nomUtilisateur   le nom d'utilisateur unique
     * @param adresseMail      l'adresse e-mail unique
     * @param motDePasseEncode le mot de passe déjà chiffré (hash BCrypt)
     * @return l'entité {@link Utilisateur} sauvegardée
     */
    @Transactional
    public Utilisateur creerUtilisateur(String nomUtilisateur, String adresseMail, String motDePasseEncode) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNomUtilisateur(nomUtilisateur);
        utilisateur.setAdresseMail(adresseMail);
        utilisateur.setMotDePasse(motDePasseEncode);
        return dao.save(utilisateur);
    }
}
