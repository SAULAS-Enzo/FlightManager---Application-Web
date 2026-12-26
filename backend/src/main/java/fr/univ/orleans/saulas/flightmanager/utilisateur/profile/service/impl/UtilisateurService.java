package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.impl;

import org.springframework.transaction.annotation.Transactional;

import fr.univ.orleans.saulas.flightmanager.utilisateur.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.IUtilisateurService;
import jakarta.persistence.EntityNotFoundException;

/**
 * Implémentation du service de consultation des données du profil utilisateur,
 * instanciée par déclaration {@code @Bean} dans {@code ProfileConfiguration}.
 */
@Transactional(readOnly = true)
public class UtilisateurService implements IUtilisateurService {

    private final UtilisateurDao dao;

    /**
     * Construit le service de profil utilisateur avec son référentiel JPA.
     *
     * @param dao le référentiel d'accès aux données {@link Utilisateur}
     */
    public UtilisateurService(final UtilisateurDao dao) {
        this.dao = dao;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Utilisateur getUserDetails(final Long id) {
        if (id == null) {
            throw new IllegalArgumentException("L'identifiant de l'utilisateur ne peut pas être null.");
        }
        return dao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Utilisateur introuvable pour l'identifiant : " + id));
    }
}
