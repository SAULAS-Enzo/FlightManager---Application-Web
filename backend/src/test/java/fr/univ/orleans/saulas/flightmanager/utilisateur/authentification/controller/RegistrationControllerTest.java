package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.security.JwtUtils;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;

@ExtendWith(MockitoExtension.class)
class RegistrationControllerTest {

    @Mock
    private UtilisateurService utilisateurService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private RegistrationController registrationController;

    private MockMvc mockMvc;
    private Utilisateur utilisateur;
    private Authentication authEnzo;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(registrationController).build();

        utilisateur = new Utilisateur();
        ReflectionTestUtils.setField(utilisateur, "id", 7L);
        utilisateur.setNomUtilisateur("enzo");
        utilisateur.setAdresseMail("enzo@ivao.fr");
        utilisateur.setMotDePasse("$2a$10$hash");

        authEnzo = new UsernamePasswordAuthenticationToken(
                "enzo",
                null,
                List.of(new SimpleGrantedAuthority("ROLE_USER")));
    }

    @Test
    @DisplayName("POST /req/connexion (JSON) retourne 200 et un jeton JWT lorsque les identifiants sont valides")
    void connecterJson_identifiantsValides_retourne200EtToken() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authEnzo);
        when(jwtUtils.genereToken("enzo")).thenReturn("jwt-mock-token");
        when(utilisateurService.findByNomUtilisateur("enzo")).thenReturn(Optional.of(utilisateur));

        mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"  enzo  \",\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-mock-token"))
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nomUtilisateur").value("enzo"))
                .andExpect(jsonPath("$.message").value("Connexion réussie."));
    }

    @Test
    @DisplayName("POST /req/connexion (JSON) retourne 401 si le corps est vide ou les champs sont absents")
    void connecterJson_corpsVideOuChampsManquants_retourne401() throws Exception {
        mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Nom d'utilisateur ou mot de passe invalide."));

        mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"enzo\",\"motDePasse\":\"   \"}"))
                .andExpect(status().isUnauthorized());

        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    @DisplayName("POST /req/connexion (JSON) retourne 401 lorsque AuthenticationManager rejette les identifiants")
    void connecterJson_mauvaisIdentifiants_retourne401() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"enzo\",\"motDePasse\":\"mauvais\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Nom d'utilisateur ou mot de passe invalide."));

        verify(jwtUtils, never()).genereToken(any());
    }

    @Test
    @DisplayName("POST /req/connexion (formulaire) authentifie et retourne 200 avec le jeton JWT")
    void connecterParFormulaire_identifiantsValides_retourne200() throws Exception {
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authEnzo);
        when(jwtUtils.genereToken("enzo")).thenReturn("jwt-form-token");
        when(utilisateurService.findByNomUtilisateur("enzo")).thenReturn(Optional.of(utilisateur));

        mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("nomUtilisateur", "enzo")
                        .param("motDePasse", "Secret123!"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("jwt-form-token"))
                .andExpect(jsonPath("$.nomUtilisateur").value("enzo"));
    }

    @Test
    @DisplayName("POST /req/inscription retourne 400 si des champs manquent ou si l'email est invalide")
    void creerUtilisateur_validationChampsEtEmail_retourne400() throws Exception {
        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"enzo\",\"adresseMail\":\"enzo@ivao.fr\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tous les champs sont obligatoires."));

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"enzo\",\"adresseMail\":\"email-invalide\","
                                + "\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("L'adresse email n'est pas valide."));

        verify(utilisateurService, never()).creerUtilisateur(any(), any(), any());
    }

    @Test
    @DisplayName("POST /req/inscription retourne 409 si le nom d'utilisateur ou l'email existe déjà")
    void creerUtilisateur_doublonNomOuEmail_retourne409() throws Exception {
        when(utilisateurService.findByNomUtilisateur("enzo")).thenReturn(Optional.of(utilisateur));

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"enzo\",\"adresseMail\":\"autre@ivao.fr\","
                                + "\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Ce nom d'utilisateur est déjà utilisé."));

        when(utilisateurService.findByNomUtilisateur("nouveau")).thenReturn(Optional.empty());
        when(utilisateurService.findByAdresseMail("enzo@ivao.fr")).thenReturn(Optional.of(utilisateur));

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"nouveau\",\"adresseMail\":\"enzo@ivao.fr\","
                                + "\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Cette adresse email est déjà utilisée."));
    }

    @Test
    @DisplayName("POST /req/inscription chiffre le mot de passe, crée l'utilisateur et retourne 201")
    void creerUtilisateur_valide_retourne201() throws Exception {
        when(utilisateurService.findByNomUtilisateur("enzo")).thenReturn(Optional.empty());
        when(utilisateurService.findByAdresseMail("enzo@ivao.fr")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("Secret123!")).thenReturn("$2a$10$hash");
        when(utilisateurService.creerUtilisateur("enzo", "enzo@ivao.fr", "$2a$10$hash"))
                .thenReturn(utilisateur);

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"  enzo  \",\"adresseMail\":\"  enzo@ivao.fr  \","
                                + "\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nomUtilisateur").value("enzo"))
                .andExpect(jsonPath("$.adresseMail").value("enzo@ivao.fr"))
                .andExpect(jsonPath("$.message").value("Compte créé avec succès."));

        verify(passwordEncoder).encode("Secret123!");
        verify(utilisateurService).creerUtilisateur("enzo", "enzo@ivao.fr", "$2a$10$hash");
    }

    @Test
    @DisplayName("GET /req/me et /req/profil gèrent les cas 401, 404 et 200 sans exposer le mot de passe")
    void profilConnecte_casNonAuthentifieIntrouvableEtSucces() throws Exception {
        mockMvc.perform(get("/req/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentification requise."));

        when(utilisateurService.findByNomUtilisateur("enzo")).thenReturn(Optional.empty());
        mockMvc.perform(get("/req/me").principal(authEnzo))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Utilisateur introuvable."));

        when(utilisateurService.findByNomUtilisateur("enzo")).thenReturn(Optional.of(utilisateur));
        mockMvc.perform(get("/req/profil").principal(authEnzo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.nomUtilisateur").value("enzo"))
                .andExpect(jsonPath("$.adresseMail").value("enzo@ivao.fr"))
                .andExpect(jsonPath("$.motDePasse").doesNotExist());
    }
}
