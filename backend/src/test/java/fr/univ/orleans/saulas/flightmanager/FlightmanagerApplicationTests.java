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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.security.JwtUtils;

@SpringBootTest
@AutoConfigureMockMvc
class FlightmanagerApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtUtils jwtUtils;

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
    void registrationThenJsonLoginAndAuthenticatedProfileSucceed() throws Exception {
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
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        String token = loginJson.get("token").asText();
        long userId = loginJson.get("id").asLong();

        mockMvc.perform(get("/api/utilisateur/" + userId))
                .andExpect(status().isUnauthorized());

        MvcResult meResult = mockMvc.perform(get("/api/utilisateur/" + userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomUtilisateur").value(username))
                .andExpect(jsonPath("$.adresseMail").value(email))
                .andReturn();

        assertFalse(meResult.getResponse().getContentAsString().contains("motDePasse"));
    }

    @Test
    void staleJwtForUnknownUserDoesNotBreakPublicEndpoint() throws Exception {
        String ghostToken = jwtUtils.genereToken("utilisateur-supprime-" + UUID.randomUUID());

        mockMvc.perform(get("/encyclopedie/fiches")
                        .header("Authorization", "Bearer " + ghostToken))
                .andExpect(status().isOk());
    }

    @Test
    void corsPreflightAllowsFrontendOrigin() throws Exception {
        mockMvc.perform(options("/req/connexion")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Authorization,Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void ficheCrudEnforcesOwnershipVisibilityAndSafeSerialization() throws Exception {
        String tokenA = registerAndLogin("piloteA-" + UUID.randomUUID());
        String tokenB = registerAndLogin("piloteB-" + UUID.randomUUID());

        // Création refusée sans token
        mockMvc.perform(post("/encyclopedie/fiches")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR\",\"description\":\"Doc METAR\",\"cheminPDF\":\"/uploads/METAR.pdf\",\"publique\":true}"))
                .andExpect(status().isUnauthorized());

        // Création d'une fiche publique par pilote A
        MvcResult publicRes = mockMvc.perform(post("/encyclopedie/fiches")
                        .header("Authorization", "Bearer " + tokenA)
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
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Notes perso\",\"description\":\"Privé\",\"cheminPDF\":\"/uploads/perso.pdf\",\"publique\":false}"))
                .andExpect(status().isCreated())
                .andReturn();
        long privateId = objectMapper.readTree(privateRes.getResponse().getContentAsString())
                .get("idFiche").asLong();

        // Pilote A voit ses 2 fiches, un visiteur anonyme ne voit que la fiche publique de A
        mockMvc.perform(get("/encyclopedie/utilisateurs/" + auteurAId + "/fiches")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/encyclopedie/utilisateurs/" + auteurAId + "/fiches"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        // Accès à la fiche privée : interdit pour pilote B, autorisé pour pilote A
        mockMvc.perform(get("/encyclopedie/fiches/" + privateId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/encyclopedie/fiches/" + privateId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("Notes perso"));

        // Modification et suppression : interdites pour pilote B, autorisées pour pilote A
        mockMvc.perform(put("/encyclopedie/fiches/" + publicId)
                        .header("Authorization", "Bearer " + tokenB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"Piratage\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/encyclopedie/fiches/" + publicId)
                        .header("Authorization", "Bearer " + tokenA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titre\":\"METAR & SPECI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titre").value("METAR & SPECI"));

        mockMvc.perform(delete("/encyclopedie/fiches/" + privateId)
                        .header("Authorization", "Bearer " + tokenB))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/encyclopedie/fiches/" + privateId)
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/encyclopedie/fiches/" + privateId)
                        .header("Authorization", "Bearer " + tokenA))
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

    private String registerAndLogin(String username) throws Exception {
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

        return objectMapper.readTree(loginResult.getResponse().getContentAsString())
                .get("token").asText();
    }
}
