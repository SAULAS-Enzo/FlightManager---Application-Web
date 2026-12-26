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
 * Contrôleur REST gérant la consultation des informations du profil d'un utilisateur.
 */
@RestController
@RequestMapping("/api/utilisateur")
public class UtilisateurController {

    private static final Logger LOG = LoggerFactory.getLogger(UtilisateurController.class);

    private final IUtilisateurService service;

    /**
     * Construit le contrôleur avec le service métier de profil utilisateur injecté par Spring.
     *
     * @param service le bean {@link IUtilisateurService} déclaré dans {@code ProfileConfiguration}
     */
    public UtilisateurController(final IUtilisateurService service) {
        this.service = service;
    }

    /**
     * Récupère les détails du profil d'un utilisateur à partir de son identifiant.
     *
     * @param id l'identifiant de l'utilisateur recherché
     * @return les informations de l'utilisateur (200), 204 si introuvable, ou 400 si la requête est invalide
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
                LOG.warn("Une erreur est survenue : {}", e.getMessage());
                return ResponseEntity.noContent().build();
            }
        }
        return ResponseEntity.badRequest().build();
    }
}
