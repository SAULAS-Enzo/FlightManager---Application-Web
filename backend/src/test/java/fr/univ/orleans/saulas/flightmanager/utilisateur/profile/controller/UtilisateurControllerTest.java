package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.IUtilisateurService;
import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
class UtilisateurControllerTest {

    @Mock
    private IUtilisateurService service;

    @InjectMocks
    private UtilisateurController utilisateurController;

    private MockMvc mockMvc;
    private Utilisateur utilisateur;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(utilisateurController).build();

        utilisateur = new Utilisateur();
        ReflectionTestUtils.setField(utilisateur, "id", 7L);
        utilisateur.setNomUtilisateur("enzo");
        utilisateur.setAdresseMail("enzo@ivao.fr");
        utilisateur.setMotDePasse("$2a$10$hash");
    }

    @Test
    @DisplayName("GET /api/utilisateur/{id} retourne 200 avec le profil et la date de création sans exposer le mot de passe")
    void getUtilisateur_existant_retourne200SansMotDePasse() throws Exception {
        when(service.getUserDetails(7L)).thenReturn(utilisateur);

        mockMvc.perform(get("/api/utilisateur/7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nomUtilisateur").value("enzo"))
                .andExpect(jsonPath("$.adresseMail").value("enzo@ivao.fr"))
                .andExpect(jsonPath("$.dateCreationCompte").exists())
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/utilisateur/{id} retourne 204 lorsque l'utilisateur n'existe pas")
    void getUtilisateur_introuvable_retourne204() throws Exception {
        when(service.getUserDetails(99L)).thenThrow(new EntityNotFoundException("Introuvable"));

        mockMvc.perform(get("/api/utilisateur/99"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GET /api/utilisateur/{id} retourne 400 lorsque l'identifiant est inférieur ou égal à 0")
    void getUtilisateur_idInvalide_retourne400() throws Exception {
        mockMvc.perform(get("/api/utilisateur/0"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
