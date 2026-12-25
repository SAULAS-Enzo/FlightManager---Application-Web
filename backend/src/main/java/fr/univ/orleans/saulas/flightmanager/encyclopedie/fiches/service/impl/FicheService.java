package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.dao.FicheDao;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.IFicheService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

/**
 * Implémentation du service métier gérant la persistance et le cycle de vie des fiches de l'encyclopédie.
 */
@Service
@Transactional(readOnly = true)
public class FicheService implements IFicheService {

    private static final Logger LOG = LoggerFactory.getLogger(FicheService.class); 
    
    private final FicheDao dao;
    private final UtilisateurDao daoUtilisateur;

    /**
     * Construit le service des fiches avec ses référentiels de données.
     *
     * @param dao            le référentiel JPA des fiches
     * @param daoUtilisateur le référentiel JPA des utilisateurs
     */
    public FicheService(FicheDao dao, UtilisateurDao daoUtilisateur) {
        this.dao = dao;
        this.daoUtilisateur = daoUtilisateur;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<List<Fiche>> getFichesUtilisateur(Long id) {
        return daoUtilisateur.findById(id).map(utilisateur -> dao.findByAuteurId(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Fiche> getFichesPubliques() {
        List<Fiche> listeFiches = new ArrayList<>();
        try {
            listeFiches = dao.findByPubliqueTrue();
        } catch (Exception e) {
            LOG.warn("Une erreur est survenue : {}", e);
        }
        return listeFiches;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Optional<Fiche> getFicheById(Long id) {
        return dao.findById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Fiche createFiche(Fiche fiche, Utilisateur auteur) {
        if (auteur != null) {
            fiche.setAuteur(auteur);
        }
        if (fiche.getDateAjout() == null) {
            fiche.setDateAjout(LocalDate.now());
        }
        return dao.save(fiche);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Optional<Fiche> updateFiche(Long id, String nouveauTitre, String nouvelleDescription, String nouveauLogoUrl,
            String nouveauCheminPDF, Boolean publique) {
        return dao.findById(id).map(fiche -> {
            if (StringUtils.hasText(nouveauTitre)) {
                fiche.setTitre(nouveauTitre.trim());
            }
            if (StringUtils.hasText(nouvelleDescription)) {
                fiche.setDescription(nouvelleDescription.trim());
            }
            if (nouveauLogoUrl != null) {
                fiche.setLogoUrl(nouveauLogoUrl.trim());
            }
            if (StringUtils.hasText(nouveauCheminPDF)) {
                fiche.setCheminPDF(nouveauCheminPDF.trim());
            }
            if (publique != null) {
                fiche.changerVisibilite(publique);
            }
            return dao.save(fiche);
        });
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public boolean deleteFiche(Long id) {
        if (!dao.existsById(id)) {
            return false;
        }
        dao.deleteById(id);
        return true;
    }
}
