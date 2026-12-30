package fr.univ.orleans.saulas.flightmanager.utilisateur.profile.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.profile.service.IUtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

/**
 * Contrôleur REST exposant les endpoints protégés par session HTTP ({@code JSESSIONID})
 * dédiés à la consultation des informations du profil d'un utilisateur.
 */
@RestController
@RequestMapping("/api/utilisateur")
public class UtilisateurController {

    /** Journal applicatif SLF4J du contrôleur de profil. */
    private static final Logger LOG = LoggerFactory.getLogger(UtilisateurController.class);

    /** Service métier de récupération des détails d'un profil utilisateur. */
    private final IUtilisateurService service;

    /**
     * Construit le contrôleur REST avec le service métier injecté par le conteneur Spring.
     *
     * @param service le bean {@link IUtilisateurService} déclaré dans {@code ProfileConfiguration}
     */
    public UtilisateurController(final IUtilisateurService service) {
        this.service = service;
    }

    /**
     * Récupère les données publiques et personnelles du profil d'un utilisateur à partir de son identifiant.
     * <p>
     * L'accès à cette route exige une session HTTP authentifiée ({@code Cookie: JSESSIONID=...}) ;
     * dans le cas contraire, Spring Security rejette la requête en amont avec un code HTTP {@code 401}.
     * </p>
     *
     * @param id l'identifiant primaire strictement positif de l'utilisateur recherché
     * @return l'entité {@link Utilisateur} sérialisée sans mot de passe (HTTP 200),
     *         HTTP 204 si aucun utilisateur ne correspond à cet identifiant,
     *         ou HTTP 400 si l'identifiant fourni est nul ou négatif
     */
    @Operation(summary = "Rechercher les données de l'utilisateur connecté", responses = {
        @ApiResponse(responseCode = "200", description = "Succes"),
        @ApiResponse(responseCode = "204", description = "Aucun résultat"),
        @ApiResponse(responseCode = "400", description = "Requete invalide")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Utilisateur> getUtilisateur(@PathVariable final Long id) {
        if (id != null && id > 0) {
            try {
                Utilisateur utilisateur = service.getUserDetails(id);
                return ResponseEntity.ok(utilisateur);
            } catch (Exception e) {
                LOG.warn("Une erreur est survenue lors de la lecture du profil {} : {}", id, e.getMessage());
                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.badRequest().build();
    }
}
