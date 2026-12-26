package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import fr.univ.orleans.saulas.flightmanager.utilisateur.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.IUtilisateurService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.impl.UtilisateurService;

/**
 * Configuration Spring déclarant les beans du module de profil utilisateur.
 */
@Configuration
public class ProfileConfiguration {

    /**
     * Instancie et configure le bean métier de consultation du profil utilisateur.
     * <p>
     * Le nom du bean est {@code profileUtilisateurService} afin d'éviter tout conflit de nom
     * avec le service {@code utilisateurService} du module d'authentification.
     * </p>
     *
     * @param dao le référentiel JPA d'accès aux entités utilisateurs
     * @return l'instance configurée de {@link IUtilisateurService}
     */
    @Bean
    IUtilisateurService profileUtilisateurService(final UtilisateurDao dao) {
        return new UtilisateurService(dao);
    }
}
