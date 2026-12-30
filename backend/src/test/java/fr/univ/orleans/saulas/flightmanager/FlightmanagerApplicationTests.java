package fr.univ.orleans.saulas.flightmanager;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class FlightmanagerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void contextLoads() {
        assertNotNull(mockMvc);
    }

    @Test
    void actuatorHealthAndOpenApiAreAccessible() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isOk());
    }

    @Test
    void invalidLoginReturnsJsonError() throws Exception {
        mockMvc.perform(post("/req/connexion")
                        .param("nomUtilisateur", "utilisateur-inexistant")
                        .param("motDePasse", "mot-de-passe-invalide"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Nom d'utilisateur ou mot de passe invalide."));
    }

    @Test
    void incompleteAndDuplicateRegistrationAreRejectedCleanly() throws Exception {
        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"nouveau\",\"adresseMail\":\"nouveau@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Tous les champs sont obligatoires."));

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"nouveau\",\"adresseMail\":\"invalide\",\"motDePasse\":\"0000\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("L'adresse email n'est pas valide."));

        String suffix = UUID.randomUUID().toString();
        String payload = "{\"nomUtilisateur\":\"dup-" + suffix + "\","
                + "\"adresseMail\":\"dup-" + suffix + "@example.com\","
                + "\"motDePasse\":\"0000\"}";

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }

    @Test
    void registrationThenSessionLoginProfileAndLogoutSucceed() throws Exception {
        String suffix = UUID.randomUUID().toString();
        String username = "utilisateur-" + suffix;
        String email = "connexion-" + suffix + "@example.com";

        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"" + username + "\","
                                + "\"adresseMail\":\"" + email + "\","
                                + "\"motDePasse\":\"0000\"}"))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"" + username + "\","
                                + "\"motDePasse\":\"0000\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Connexion réussie."))
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session, "La connexion doit initialiser une session HTTP");

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        long userId = loginJson.get("id").asLong();

        mockMvc.perform(get("/api/utilisateur/" + userId))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/req/me").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomUtilisateur").value(username));

        MvcResult profileResult = mockMvc.perform(get("/api/utilisateur/" + userId)
                        .session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomUtilisateur").value(username))
                .andExpect(jsonPath("$.adresseMail").value(email))
                .andReturn();

        assertFalse(profileResult.getResponse().getContentAsString().contains("motDePasse"));

        // Déconnexion : invalide la session HTTP côté serveur
        mockMvc.perform(post("/req/deconnexion").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Déconnexion réussie."));

        mockMvc.perform(get("/api/utilisateur/" + userId).session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsPreflightAllowsFrontendOriginWithCredentials() throws Exception {
        mockMvc.perform(options("/req/connexion")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void ficheCrudEnforcesOwnershipVisibilityAndSafeSerialization() throws Exception {
        MockHttpSession sessionA = registerAndLogin("piloteA-" + UUID.randomUUID());
        MockHttpSession sessionB = registerAndLogin("piloteB-" + UUID.randomUUID());

        // Création refusée sans session
        mockMvc.perform(post("/encyclopedie/fiches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR\",\"description\":\"Doc METAR\",\"cheminPDF\":\"/uploads/METAR.pdf\",\"publique\":true}"))
                .andExpect(status().isUnauthorized());

        // Création d'une fiche publique par pilote A
        MvcResult publicRes = mockMvc.perform(post("/encyclopedie/fiches")
                        .session(sessionA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR\",\"description\":\"Doc METAR\",\"cheminPDF\":\"/uploads/METAR.pdf\",\"publique\":true}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titre").value("METAR"))
                .andExpect(jsonPath("$.publique").value(true))
                .andReturn();

        String publicJson = publicRes.getResponse().getContentAsString();
        assertFalse(publicJson.contains("motDePasse"), "Le hash du mot de passe ne doit jamais fuiter");
        assertFalse(publicJson.contains("adresseMail"), "L'email privé de l'auteur ne doit pas fuiter sur une fiche");
        JsonNode publicNode = objectMapper.readTree(publicJson);
        long publicId = publicNode.get("idFiche").asLong();
        long auteurAId = publicNode.get("auteur").get("id").asLong();

        // Création d'une fiche privée par pilote A
        MvcResult privateRes = mockMvc.perform(post("/encyclopedie/fiches")
                        .session(sessionA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Notes perso\",\"description\":\"Privé\",\"cheminPDF\":\"/uploads/perso.pdf\",\"publique\":false}"))
                .andExpect(status().isCreated())
                .andReturn();
        long privateId = objectMapper.readTree(privateRes.getResponse().getContentAsString())
                .get("idFiche").asLong();

        // Pilote A voit ses 2 fiches, un visiteur anonyme ne voit que la fiche publique de A
        mockMvc.perform(get("/encyclopedie/utilisateurs/" + auteurAId + "/fiches")
                        .session(sessionA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/encyclopedie/utilisateurs/" + auteurAId + "/fiches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Accès à la fiche privée : interdit pour pilote B, autorisé pour pilote A
        mockMvc.perform(get("/encyclopedie/fiches/" + privateId)
                        .session(sessionB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/encyclopedie/fiches/" + privateId)
                        .session(sessionA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Notes perso"));

        // Modification et suppression : interdites pour pilote B, autorisées pour pilote A
        mockMvc.perform(put("/encyclopedie/fiches/" + publicId)
                        .session(sessionB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Piratage\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/encyclopedie/fiches/" + publicId)
                        .session(sessionA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR & SPECI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("METAR & SPECI"));

        mockMvc.perform(delete("/encyclopedie/fiches/" + privateId)
                        .session(sessionB))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/encyclopedie/fiches/" + privateId)
                        .session(sessionA))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/encyclopedie/fiches/" + privateId)
                        .session(sessionA))
                .andExpect(status().isNotFound());
    }

    @Test
    void utilisateurAndFicheTablesAreCreatedInConfiguredDatabase() {
        Integer utilisateurCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE (LOWER(table_schema) = LOWER(DATABASE()) OR LOWER(table_catalog) = LOWER(DATABASE())) "
                        + "AND LOWER(table_name) = 'utilisateur'",
                Integer.class);
        Integer ficheCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE (LOWER(table_schema) = LOWER(DATABASE()) OR LOWER(table_catalog) = LOWER(DATABASE())) "
                        + "AND LOWER(table_name) = 'fiche'",
                Integer.class);

        assertEquals(1, utilisateurCount, "Hibernate should create the utilisateur table");
        assertEquals(1, ficheCount, "Hibernate should create the fiche table");
    }

    private MockHttpSession registerAndLogin(final String username) throws Exception {
        String email = username + "@example.com";
        mockMvc.perform(post("/req/inscription")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"" + username + "\","
                                + "\"adresseMail\":\"" + email + "\","
                                + "\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isCreated());

        MvcResult loginResult = mockMvc.perform(post("/req/connexion")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nomUtilisateur\":\"" + username + "\","
                                + "\"motDePasse\":\"Secret123!\"}"))
                .andExpect(status().isOk())
                .andReturn();

        MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
        assertNotNull(session);
        return session;
    }
}
