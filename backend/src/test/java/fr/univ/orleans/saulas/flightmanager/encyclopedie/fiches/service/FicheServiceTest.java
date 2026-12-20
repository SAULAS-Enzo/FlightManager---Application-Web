package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.dao.FicheDao;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.impl.FicheService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.dao.UtilisateurDao;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;

@ExtendWith(MockitoExtension.class)
class FicheServiceTest {

    @Mock
    private FicheDao ficheDao;

    @Mock
    private UtilisateurDao utilisateurDao;

    @InjectMocks
    private FicheService ficheService;

    private Utilisateur auteur;
    private Fiche fichePublique;
    private Fiche fichePrivee;

    @BeforeEach
    void setUp() {
        auteur = new Utilisateur();
        ReflectionTestUtils.setField(auteur, "id", 1L);
        auteur.setNomUtilisateur("pilote1");
        auteur.setAdresseMail("pilote1@ivao.fr");
        auteur.setMotDePasse("hash");

        fichePublique = new Fiche(
                auteur,
                "METAR & TAF",
                "Lecture des messages météo",
                "/uploads/logo-metar.png",
                "/uploads/metar.pdf",
                LocalDate.of(2026, 12, 1),
                true);
        ReflectionTestUtils.setField(fichePublique, "idFiche", 10L);

        fichePrivee = new Fiche(
                auteur,
                "Notes IFR",
                "Procédures personnelles",
                null,
                "/uploads/ifr.pdf",
                LocalDate.of(2026, 12, 5),
                false);
        ReflectionTestUtils.setField(fichePrivee, "idFiche", 11L);
    }

    @Test
    @DisplayName("getFichesUtilisateur retourne les fiches si l'utilisateur existe")
    void getFichesUtilisateur_utilisateurExistant_retourneSesFiches() {
        when(utilisateurDao.findById(1L)).thenReturn(Optional.of(auteur));
        when(ficheDao.findByAuteurId(1L)).thenReturn(List.of(fichePublique, fichePrivee));

        Optional<List<Fiche>> resultat = ficheService.getFichesUtilisateur(1L);

        assertTrue(resultat.isPresent());
        assertEquals(2, resultat.get().size());
        verify(utilisateurDao).findById(1L);
        verify(ficheDao).findByAuteurId(1L);
    }

    @Test
    @DisplayName("getFichesUtilisateur retourne Optional.empty si l'utilisateur est introuvable")
    void getFichesUtilisateur_utilisateurInexistant_retourneVide() {
        when(utilisateurDao.findById(99L)).thenReturn(Optional.empty());

        Optional<List<Fiche>> resultat = ficheService.getFichesUtilisateur(99L);

        assertTrue(resultat.isEmpty());
        verify(ficheDao, never()).findByAuteurId(any());
    }

    @Test
    @DisplayName("getFichesPubliques retourne uniquement les fiches publiques du DAO")
    void getFichesPubliques_retourneListePublique() {
        when(ficheDao.findByPubliqueTrue()).thenReturn(List.of(fichePublique));

        List<Fiche> resultat = ficheService.getFichesPubliques();

        assertEquals(1, resultat.size());
        assertSame(fichePublique, resultat.get(0));
        verify(ficheDao).findByPubliqueTrue();
    }

    @Test
    @DisplayName("getFicheById délègue la recherche au DAO")
    void getFicheById_retourneResultatDao() {
        when(ficheDao.findById(10L)).thenReturn(Optional.of(fichePublique));
        when(ficheDao.findById(999L)).thenReturn(Optional.empty());

        assertTrue(ficheService.getFicheById(10L).isPresent());
        assertTrue(ficheService.getFicheById(999L).isEmpty());
    }

    @Test
    @DisplayName("createFiche assigne l'auteur et initialise la date du jour si absente")
    void createFiche_avecAuteurEtDateNull_assigneAuteurEtDateDuJour() {
        Fiche nouvelle = new Fiche();
        nouvelle.setTitre("Phraséologie VFR");
        nouvelle.setDescription("Bases radio");
        nouvelle.setCheminPDF("/uploads/vfr.pdf");
        nouvelle.setDateAjout(null);

        when(ficheDao.save(nouvelle)).thenReturn(nouvelle);

        Fiche sauvegardee = ficheService.createFiche(nouvelle, auteur);

        assertSame(auteur, sauvegardee.getAuteur());
        assertNotNull(sauvegardee.getDateAjout());
        verify(ficheDao).save(nouvelle);
    }

    @Test
    @DisplayName("createFiche conserve l'auteur et la date existants si auteur passé à null")
    void createFiche_sansAuteurAvecDateExistante_conserveValeurs() {
        LocalDate dateFixe = LocalDate.of(2026, 11, 20);
        fichePublique.setDateAjout(dateFixe);
        when(ficheDao.save(fichePublique)).thenReturn(fichePublique);

        Fiche sauvegardee = ficheService.createFiche(fichePublique, null);

        assertSame(auteur, sauvegardee.getAuteur());
        assertEquals(dateFixe, sauvegardee.getDateAjout());
        verify(ficheDao).save(fichePublique);
    }

    @Test
    @DisplayName("updateFiche nettoie (trim) et met à jour tous les champs fournis")
    void updateFiche_ficheExistante_metAJourChampsEtTrim() {
        when(ficheDao.findById(11L)).thenReturn(Optional.of(fichePrivee));
        when(ficheDao.save(fichePrivee)).thenReturn(fichePrivee);

        Optional<Fiche> resultat = ficheService.updateFiche(
                11L,
                "  Approches ILS  ",
                "  Guide complet ILS Cat I/II/III  ",
                "  /uploads/ils.png  ",
                "  /uploads/ils.pdf  ",
                Boolean.TRUE);

        assertTrue(resultat.isPresent());
        Fiche maj = resultat.get();
        assertEquals("Approches ILS", maj.getTitre());
        assertEquals("Guide complet ILS Cat I/II/III", maj.getDescription());
        assertEquals("/uploads/ils.png", maj.getLogoUrl());
        assertEquals("/uploads/ils.pdf", maj.getCheminPDF());
        assertTrue(maj.estPublique());
        verify(ficheDao).save(fichePrivee);
    }

    @Test
    @DisplayName("updateFiche ignore les textes vides ou null et conserve les anciennes valeurs")
    void updateFiche_champsVidesOuNull_conserveValeursExistantes() {
        when(ficheDao.findById(10L)).thenReturn(Optional.of(fichePublique));
        when(ficheDao.save(fichePublique)).thenReturn(fichePublique);

        Optional<Fiche> resultat = ficheService.updateFiche(10L, "   ", null, null, "", null);

        assertTrue(resultat.isPresent());
        assertEquals("METAR & TAF", resultat.get().getTitre());
        assertEquals("Lecture des messages météo", resultat.get().getDescription());
        assertEquals("/uploads/logo-metar.png", resultat.get().getLogoUrl());
        assertEquals("/uploads/metar.pdf", resultat.get().getCheminPDF());
        assertTrue(resultat.get().estPublique());
    }

    @Test
    @DisplayName("updateFiche retourne Optional.empty si la fiche n'existe pas")
    void updateFiche_ficheInexistante_retourneVide() {
        when(ficheDao.findById(404L)).thenReturn(Optional.empty());

        Optional<Fiche> resultat = ficheService.updateFiche(404L, "Titre", "Desc", null, "/a.pdf", true);

        assertTrue(resultat.isEmpty());
        verify(ficheDao, never()).save(any());
    }

    @Test
    @DisplayName("deleteFiche supprime et retourne true si la fiche existe")
    void deleteFiche_existante_supprimeEtRetourneTrue() {
        when(ficheDao.existsById(10L)).thenReturn(true);

        boolean supprimee = ficheService.deleteFiche(10L);

        assertTrue(supprimee);
        verify(ficheDao).deleteById(10L);
    }

    @Test
    @DisplayName("deleteFiche retourne false sans supprimer si la fiche est introuvable")
    void deleteFiche_inexistante_retourneFalse() {
        when(ficheDao.existsById(404L)).thenReturn(false);

        boolean supprimee = ficheService.deleteFiche(404L);

        assertFalse(supprimee);
        verify(ficheDao, never()).deleteById(any());
    }
}
