package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.controller;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.security.JwtUtils;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.model.Utilisateur;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;

import org.slf4j.Logger;

/**
 * Contrôleur REST gérant l'inscription, l'authentification (émission de jetons JWT)
 * et la consultation du profil de l'utilisateur connecté.
 */
@RestController
public class RegistrationController {

    private static final String EMAIL_PATTERN = "\\S+@\\S+\\.\\S+";

    private static final Logger LOG = LoggerFactory.getLogger(RegistrationController.class);

    private static final String NOM_UTILISATEUR = "nomUtilisateur";
    private static final String MESSAGE = "message";


    private final UtilisateurService utilisateurService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    /**
     * Construit le contrôleur d'authentification et d'inscription avec ses dépendances.
     *
     * @param utilisateurService    le service métier de gestion des utilisateurs
     * @param passwordEncoder       l'encodeur de mots de passe BCrypt
     * @param authenticationManager le gestionnaire d'authentification Spring Security
     * @param jwtUtils              le composant de génération de jetons JWT
     */
    public RegistrationController(UtilisateurService utilisateurService,
                                  PasswordEncoder passwordEncoder,
                                  AuthenticationManager authenticationManager,
                                  JwtUtils jwtUtils) {
        this.utilisateurService = utilisateurService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Authentifie un utilisateur à partir d'une charge utile JSON et retourne un jeton JWT.
     *
     * @param request les identifiants de connexion transmis en JSON
     * @return une réponse HTTP 200 contenant le jeton JWT, ou 401 si les identifiants sont invalides
     */
    @PostMapping(value = "/req/connexion", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> connecter(@RequestBody(required = false) LoginRequest request) {
        if (request == null) {
            return erreurConnexion();
        }
        return authentifier(request.nomUtilisateur(), request.motDePasse());
    }

    /**
     * Authentifie un utilisateur à partir de paramètres de formulaire ou de requête HTTP.
     *
     * @param nomUtilisateur le nom d'utilisateur saisi
     * @param motDePasse     le mot de passe en clair saisi
     * @return une réponse HTTP 200 contenant le jeton JWT, ou 401 si les identifiants sont invalides
     */
    @PostMapping(value = "/req/connexion", consumes = "!application/json",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> connecterParFormulaire(
            @RequestParam(required = false) String nomUtilisateur,
            @RequestParam(required = false) String motDePasse) {
        return authentifier(nomUtilisateur, motDePasse);
    }

    /**
     * Vérifie les identifiants auprès de l'{@link AuthenticationManager} et génère la réponse contenant le JWT.
     *
     * @param nomUtilisateur le nom d'utilisateur à authentifier
     * @param motDePasse     le mot de passe associé
     * @return une réponse HTTP 200 en cas de succès, ou 401 en cas d'échec
     */
    private ResponseEntity<?> authentifier(String nomUtilisateur, String motDePasse) {
        if (!StringUtils.hasText(nomUtilisateur) || !StringUtils.hasText(motDePasse)) {
            return erreurConnexion();
        }

        String usernameClean = nomUtilisateur.trim();

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usernameClean, motDePasse));

            Map<String, Object> result = new HashMap<>();
            result.put("token", jwtUtils.genereToken(usernameClean));
            result.put("type", "Bearer");
            result.put(NOM_UTILISATEUR, usernameClean);
            utilisateurService.findByNomUtilisateur(usernameClean)
                    .ifPresent(u -> result.put("id", u.getId()));
            result.put(MESSAGE, "Connexion réussie.");
            LOG.info("Utilisateur {} connecté !", usernameClean);
            return ResponseEntity.ok(result);
        } catch (AuthenticationException exception) {
            LOG.warn("Échec d'authentification pour '{}': {}", usernameClean, exception.getMessage());
            return erreurConnexion();
        }
    }

    /**
     * Construit la réponse standardisée d'échec d'authentification (HTTP 401).
     *
     * @return une réponse HTTP 401 contenant un message d'erreur générique
     */
    private ResponseEntity<Map<String, String>> erreurConnexion() {
        LOG.warn("Nom d'utilisateur ou mot de passe invalide");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(MESSAGE, "Nom d'utilisateur ou mot de passe invalide."));
    }

    /**
     * Inscrit un nouvel utilisateur après validation des champs, du format d'e-mail et de l'unicité.
     *
     * @param request les informations d'inscription du nouvel utilisateur
     * @return le profil créé (201), une erreur de validation (400) ou un conflit d'unicité (409)
     */
    @PostMapping(value = "/req/inscription", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> creerUtilisateur(
            @RequestBody(required = false) RegistrationRequest request) {
        if (request == null
                || !StringUtils.hasText(request.nomUtilisateur())
                || !StringUtils.hasText(request.adresseMail())
                || !StringUtils.hasText(request.motDePasse())) {
            return error(HttpStatus.BAD_REQUEST, "Tous les champs sont obligatoires.");
        }

        String nomUtilisateur = request.nomUtilisateur().trim();
        String adresseMail = request.adresseMail().trim();
        if (!adresseMail.matches(EMAIL_PATTERN)) {
            return error(HttpStatus.BAD_REQUEST, "L'adresse email n'est pas valide.");
        }
        if (utilisateurService.findByNomUtilisateur(nomUtilisateur).isPresent()) {
            return error(HttpStatus.CONFLICT, "Ce nom d'utilisateur est déjà utilisé.");
        }
        if (utilisateurService.findByAdresseMail(adresseMail).isPresent()) {
            return error(HttpStatus.CONFLICT, "Cette adresse email est déjà utilisée.");
        }

        Utilisateur cree = utilisateurService.creerUtilisateur(
                nomUtilisateur,
                adresseMail,
                passwordEncoder.encode(request.motDePasse()));

        Map<String, Object> body = new HashMap<>();
        if (cree.getId() != null) {
            body.put("id", cree.getId());
        }
        body.put(NOM_UTILISATEUR, cree.getNomUtilisateur());
        body.put("adresseMail", cree.getAdresseMail());
        body.put(MESSAGE, "Compte créé avec succès.");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    /**
     * Retourne les informations publiques du profil de l'utilisateur actuellement authentifié.
     *
     * @param authentication le contexte d'authentification Spring Security courant
     * @return les informations du profil (200), 401 si non connecté, ou 404 si l'utilisateur n'existe plus
     */
    @GetMapping(value = {"/req/me", "/req/profil"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> profilConnecte(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return error(HttpStatus.UNAUTHORIZED, "Authentification requise.");
        }

        return utilisateurService.findByNomUtilisateur(authentication.getName())
                .<ResponseEntity<?>>map(utilisateur -> {
                    Map<String, Object> profil = new HashMap<>();
                    profil.put("id", utilisateur.getId());
                    profil.put(NOM_UTILISATEUR, utilisateur.getNomUtilisateur());
                    profil.put("adresseMail", utilisateur.getAdresseMail());
                    return ResponseEntity.ok(profil);
                })
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));
    }

    /**
     * Construit une réponse JSON d'erreur uniforme avec le code HTTP souhaité.
     *
     * @param status  le statut HTTP à retourner
     * @param message le message explicatif destiné au client
     * @return la réponse HTTP formatée en JSON
     */
    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of(MESSAGE, message));
    }

    /**
     * Données de requête pour l'inscription d'un nouvel utilisateur.
     *
     * @param nomUtilisateur le nom d'utilisateur souhaité
     * @param adresseMail    l'adresse e-mail de l'utilisateur
     * @param motDePasse     le mot de passe en clair à chiffrer
     */
    public record RegistrationRequest(String nomUtilisateur,
                                      String adresseMail,
                                      String motDePasse) {}

    /**
     * Données de requête pour la connexion d'un utilisateur en JSON.
     *
     * @param nomUtilisateur le nom d'utilisateur
     * @param motDePasse     le mot de passe en clair
     */
    public record LoginRequest(String nomUtilisateur, String motDePasse) {}
}
