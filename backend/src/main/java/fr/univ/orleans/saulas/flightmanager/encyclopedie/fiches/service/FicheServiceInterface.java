package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service;

import java.util.List;
import java.util.Optional;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

/**
 * Interface du service métier pour la gestion des fiches de l'encyclopédie.
 */
public interface FicheServiceInterface {

    /**
     * Récupère toutes les fiches appartenant à un utilisateur donné.
     *
     * @param id l'identifiant de l'utilisateur
     * @return toutes les fiches appartenant à l'utilisateur si celui-ci existe
     */
    Optional<List<Fiche>> getFichesUtilisateur(Long id);

    /**
     * Récupère la liste de toutes les fiches publiques de l'encyclopédie.
     *
     * @return la liste de toutes les fiches publiques
     */
    List<Fiche> getFichesPubliques();

    /**
     * Recherche une fiche par son identifiant unique.
     *
     * @param id l'identifiant de la fiche
     * @return la fiche correspondante si elle existe
     */
    Optional<Fiche> getFicheById(Long id);

    /**
     * Crée et persiste une nouvelle fiche.
     *
     * @param fiche  la fiche à enregistrer
     * @param auteur l'auteur associé (optionnel)
     * @return la fiche créée
     */
    Fiche createFiche(Fiche fiche, Utilisateur auteur);

    /**
     * Met à jour les informations d'une fiche existante.
     *
     * @param id                  l'identifiant de la fiche à modifier
     * @param nouveauTitre        le nouveau titre
     * @param nouvelleDescription la nouvelle description
     * @param nouveauLogoUrl      la nouvelle URL de logo
     * @param nouveauCheminPDF    le nouveau chemin du PDF
     * @param publique            la nouvelle visibilité
     * @return la fiche mise à jour si trouvée
     */
    Optional<Fiche> updateFiche(Long id, String nouveauTitre, String nouvelleDescription, String nouveauLogoUrl,
            String nouveauCheminPDF, Boolean publique);

    /**
     * Supprime une fiche par son identifiant.
     *
     * @param id l'identifiant de la fiche à supprimer
     * @return true si la fiche existait et a été supprimée, false sinon
     */
    boolean deleteFiche(Long id);
}
