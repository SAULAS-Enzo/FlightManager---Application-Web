package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;

/**
 * Référentiel Spring Data JPA pour l'accès aux entités {@link Fiche} en base de données.
 */
public interface FicheDao extends JpaRepository<Fiche, Long> {

    /**
     * Recherche l'ensemble des fiches marquées comme publiques.
     *
     * @return la liste des fiches publiques
     */
    List<Fiche> findByPubliqueTrue();

    /**
     * Recherche toutes les fiches créées par un auteur donné.
     *
     * @param id l'identifiant de l'utilisateur auteur
     * @return la liste des fiches associées à cet auteur
     */
    List<Fiche> findByAuteurId(Long id);

    /**
     * Recherche une fiche par son titre
     * @param titre le titre de la fiche
     * @return une liste de fiche correspondant au titre donné
     */
    List<Fiche> findByTitre(String titre);
}
