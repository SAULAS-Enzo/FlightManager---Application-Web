package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service;

import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;

/**
 * Contrat du service métier gérant la consultation des informations du profil utilisateur.
 */
public interface IUtilisateurService {

    /**
     * Recherche les données relatives à l'utilisateur portant l'identifiant fourni.
     *
     * @param id l'identifiant unique de l'utilisateur recherché
     * @return l'entité {@link Utilisateur} correspondante
     */
    Utilisateur getUserDetails(Long id);
}
