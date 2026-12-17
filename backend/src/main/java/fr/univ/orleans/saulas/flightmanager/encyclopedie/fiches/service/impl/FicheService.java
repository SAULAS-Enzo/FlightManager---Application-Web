package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.dao.FicheDao;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.FicheServiceInterface;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

@Service
@Transactional(readOnly = true)
public class FicheService implements FicheServiceInterface {

    private final FicheDao dao;
    private final UtilisateurDao daoUtilisateur;

    public FicheService(FicheDao dao, UtilisateurDao daoUtilisateur) {
        this.dao = dao;
        this.daoUtilisateur = daoUtilisateur;
    }

    @Override
    public Optional<List<Fiche>> getFichesUtilisateur(Long id) {
        return daoUtilisateur.findById(id)
                .map(utilisateur -> dao.findByAuteurId(id));
    }

    @Override
    public List<Fiche> getFichesPubliques() {
        return dao.findByPubliqueTrue();
    }

    @Override
    public Optional<Fiche> getFicheById(Long id) {
        return dao.findById(id);
    }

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
