package fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.model.Fiche;
import fr.univ.orleans.saulas.flightmanager.encyclopedie.fiches.service.FicheServiceInterface;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;

@ExtendWith(MockitoExtension.class)
class FicheControllerTest {

    @Mock
    private FicheServiceInterface ficheService;

    @Mock
    private UtilisateurService utilisateurService;

    @InjectMocks
    private FicheController ficheController;

    private MockMvc mockMvc;
    private Utilisateur piloteA;
    private Fiche fichePublique;
    private Fiche fichePrivee;
    private Authentication authPiloteA;
    private Authentication authPiloteB;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(ficheController).build();

        piloteA = new Utilisateur();
        ReflectionTestUtils.setField(piloteA, "id", 1L);
        piloteA.setNomUtilisateur("piloteA");
        piloteA.setAdresseMail("piloteA@ivao.fr");
        piloteA.setMotDePasse("hash");

        fichePublique = new Fiche(
                piloteA,
                "METAR",
                "Décodage METAR",
                "/uploads/metar.png",
                "/uploads/metar.pdf",
                LocalDate.of(2026, 12, 1),
                true);
        ReflectionTestUtils.setField(fichePublique, "idFiche", 10L);

        fichePrivee = new Fiche(
                piloteA,
                "Checklist privée",
                "Notes personnelles",
                null,
                "/uploads/prive.pdf",
                LocalDate.of(2026, 12, 2),
                false);
        ReflectionTestUtils.setField(fichePrivee, "idFiche", 11L);

        List<SimpleGrantedAuthority> roles = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        authPiloteA = new UsernamePasswordAuthenticationToken("piloteA", null, roles);
        authPiloteB = new UsernamePasswordAuthenticationToken("piloteB", null, roles);
    }

    @Test
    @DisplayName("GET /encyclopedie/fiches retourne 200 et la liste des fiches publiques")
    void getFichesPubliques_retourne200EtListe() throws Exception {
        when(ficheService.getFichesPubliques()).thenReturn(List.of(fichePublique));

        mockMvc.perform(get("/encyclopedie/fiches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titre").value("METAR"));
    }

    @Test
    @DisplayName("GET /encyclopedie/fiches/{id} retourne 404 si la fiche n'existe pas")
    void getFicheById_introuvable_retourne404() throws Exception {
        when(ficheService.getFicheById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/encyclopedie/fiches/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Fiche introuvable."));
    }

    @Test
    @DisplayName("GET /encyclopedie/fiches/{id} retourne 200 pour une fiche publique sans authentification")
    void getFicheById_publiqueSansAuth_retourne200() throws Exception {
        when(ficheService.getFicheById(10L)).thenReturn(Optional.of(fichePublique));

        mockMvc.perform(get("/encyclopedie/fiches/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("METAR"));
    }

    @Test
    @DisplayName("GET /encyclopedie/fiches/{id} retourne 403 pour une fiche privée consultée par un tiers")
    void getFicheById_priveeParTiers_retourne403() throws Exception {
        when(ficheService.getFicheById(11L)).thenReturn(Optional.of(fichePrivee));

        mockMvc.perform(get("/encyclopedie/fiches/11").principal(authPiloteB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Cette fiche est privée."));
    }

    @Test
    @DisplayName("GET /encyclopedie/fiches/{id} retourne 200 pour une fiche privée consultée par son auteur")
    void getFicheById_priveeParAuteur_retourne200() throws Exception {
        when(ficheService.getFicheById(11L)).thenReturn(Optional.of(fichePrivee));

        mockMvc.perform(get("/encyclopedie/fiches/11").principal(authPiloteA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Checklist privée"));
    }

    @Test
    @DisplayName("GET /encyclopedie/utilisateurs/{id}/fiches retourne 404 si l'utilisateur n'existe pas")
    void getFichesUtilisateur_utilisateurInexistant_retourne404() throws Exception {
        when(utilisateurService.findById(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/encyclopedie/utilisateurs/99/fiches"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("GET /encyclopedie/utilisateurs/{id}/fiches retourne toutes les fiches au propriétaire et filtre pour un tiers")
    void getFichesUtilisateur_filtreSelonProprietaire() throws Exception {
        when(utilisateurService.findById(1L)).thenReturn(Optional.of(piloteA));
        when(ficheService.getFichesUtilisateur(1L)).thenReturn(Optional.of(List.of(fichePublique, fichePrivee)));

        mockMvc.perform(get("/encyclopedie/utilisateurs/1/fiches").principal(authPiloteA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/encyclopedie/utilisateurs/1/fiches").principal(authPiloteB))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titre").value("METAR"));
    }

    @Test
    @DisplayName("GET /encyclopedie/mes-fiches retourne 401 si non connecté et 200 si authentifié")
    void getMesFiches_verifieAuthentification() throws Exception {
        mockMvc.perform(get("/encyclopedie/mes-fiches"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentification requise."));

        when(utilisateurService.findByNomUtilisateur("piloteA")).thenReturn(Optional.of(piloteA));
        when(ficheService.getFichesUtilisateur(1L)).thenReturn(Optional.of(List.of(fichePublique, fichePrivee)));

        mockMvc.perform(get("/encyclopedie/mes-fiches").principal(authPiloteA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("POST /encyclopedie/fiches retourne 401 sans authentification et 400 si des champs obligatoires manquent")
    void creerFiche_erreursAuthentificationEtValidation() throws Exception {
        mockMvc.perform(post("/encyclopedie/fiches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"VFR\",\"description\":\"Cours\",\"cheminPDF\":\"/uploads/vfr.pdf\"}"))
                .andExpect(status().isUnauthorized());

        when(utilisateurService.findByNomUtilisateur("piloteA")).thenReturn(Optional.of(piloteA));

        mockMvc.perform(post("/encyclopedie/fiches")
                        .principal(authPiloteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"VFR\",\"description\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Le titre, la description et le chemin du PDF sont obligatoires."));

        verify(ficheService, never()).createFiche(any(), any());
    }

    @Test
    @DisplayName("POST /encyclopedie/fiches crée la fiche et retourne 201 lorsque la requête est valide")
    void creerFiche_valide_retourne201() throws Exception {
        when(utilisateurService.findByNomUtilisateur("piloteA")).thenReturn(Optional.of(piloteA));
        when(ficheService.createFiche(any(Fiche.class), eq(piloteA))).thenReturn(fichePublique);

        mockMvc.perform(post("/encyclopedie/fiches")
                        .principal(authPiloteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR\",\"description\":\"Décodage METAR\","
                                + "\"logoUrl\":\"/uploads/metar.png\",\"cheminPDF\":\"/uploads/metar.pdf\","
                                + "\"publique\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("METAR"));

        verify(ficheService).createFiche(any(Fiche.class), eq(piloteA));
    }

    @Test
    @DisplayName("PUT /encyclopedie/fiches/{id} gère les erreurs 400, 404, 403 et la mise à jour 200")
    void modifierFiche_casErreursEtSucces() throws Exception {
        mockMvc.perform(put("/encyclopedie/fiches/10").principal(authPiloteA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Les données de mise à jour sont obligatoires."));

        when(ficheService.getFicheById(99L)).thenReturn(Optional.empty());
        mockMvc.perform(put("/encyclopedie/fiches/99")
                        .principal(authPiloteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Nouveau\"}"))
                .andExpect(status().isNotFound());

        when(ficheService.getFicheById(10L)).thenReturn(Optional.of(fichePublique));
        mockMvc.perform(put("/encyclopedie/fiches/10")
                        .principal(authPiloteB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Piratage\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Vous n'êtes pas autorisé à modifier cette fiche."));

        Fiche modifiee = new Fiche(
                piloteA,
                "METAR & SPECI",
                "Décodage METAR",
                "/uploads/metar.png",
                "/uploads/metar.pdf",
                LocalDate.of(2026, 12, 1),
                true);
        when(ficheService.updateFiche(10L, "METAR & SPECI", null, null, null, null))
                .thenReturn(Optional.of(modifiee));

        mockMvc.perform(put("/encyclopedie/fiches/10")
                        .principal(authPiloteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR & SPECI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("METAR & SPECI"));
    }

    @Test
    @DisplayName("DELETE /encyclopedie/fiches/{id} gère 404, 403 et supprime en 204 pour l'auteur")
    void supprimerFiche_casErreursEtSucces() throws Exception {
        when(ficheService.getFicheById(99L)).thenReturn(Optional.empty());
        mockMvc.perform(delete("/encyclopedie/fiches/99").principal(authPiloteA))
                .andExpect(status().isNotFound());

        when(ficheService.getFicheById(11L)).thenReturn(Optional.of(fichePrivee));
        mockMvc.perform(delete("/encyclopedie/fiches/11").principal(authPiloteB))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("Vous n'êtes pas autorisé à supprimer cette fiche."));
        verify(ficheService, never()).deleteFiche(any());

        mockMvc.perform(delete("/encyclopedie/fiches/11").principal(authPiloteA))
                .andExpect(status().isNoContent());
        verify(ficheService).deleteFiche(11L);
    }
}
