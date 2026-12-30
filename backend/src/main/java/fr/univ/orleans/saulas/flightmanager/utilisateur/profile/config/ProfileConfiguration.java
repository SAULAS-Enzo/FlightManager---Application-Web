package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import fr.univ.orleans.saulas.flightmanager.utilisateur.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.IUtilisateurService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.impl.UtilisateurService;

/**
 * Classe de configuration Spring dédiée à l'assemblage par {@link Bean} des composants
 * métiers du sous-module de consultation de profil utilisateur.
 */
@Configuration
public class ProfileConfiguration {

    /**
     * Constructeur par défaut de la configuration du module profil.
     */
    public ProfileConfiguration() {
    }

    /**
     * Instancie et expose dans le conteneur IoC Spring le service métier de consultation du profil.
     * <p>
     * Le bean est enregistré sous l'identifiant {@code profileUtilisateurService} afin d'éviter toute
     * collision de nom avec le bean {@code utilisateurService} du sous-module d'authentification.
     * </p>
     *
     * @param dao le référentiel Spring Data JPA permettant d'interroger la table {@code utilisateur}
     * @return l'implémentation {@link IUtilisateurService} prête à être injectée dans les contrôleurs
     */
    @Bean
    IUtilisateurService profileUtilisateurService(final UtilisateurDao dao) {
        return new UtilisateurService(dao);
    }
}
