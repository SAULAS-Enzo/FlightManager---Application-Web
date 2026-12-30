package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.controller;

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolderStrategy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;
import fr.univ.orleans.saulas.flightmanager.utilisateur.model.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Contrôleur REST gérant l'inscription des comptes utilisateurs, l'ouverture de session HTTP
 * ({@code JSESSIONID}) et la vérification de l'état d'authentification courant.
 * <p>
 * Depuis Spring Security 6, la persistance du {@link SecurityContext} en session n'est plus implicite
 * lors d'une authentification programmatique : ce contrôleur utilise explicitement
 * {@link HttpSessionSecurityContextRepository} afin de lier l'objet {@link Authentication} à la
 * {@code HttpSession} du conteneur Tomcat et d'émettre l'en-tête {@code Set-Cookie: JSESSIONID=...}.
 * </p>
 */
@RestController
public class AuthController {

    /** Expression régulière minimale de validation syntaxique d'une adresse e-mail. */
    private static final String EMAIL_PATTERN = "\\S+@\\S+\\.\\S+";

    /** Journal applicatif SLF4J du contrôleur d'authentification. */
    private static final Logger LOG = LoggerFactory.getLogger(AuthController.class);

    /** Clé JSON standardisée portant le pseudonyme de l'utilisateur. */
    private static final String NOM_UTILISATEUR = "nomUtilisateur";

    /** Clé JSON standardisée portant le message informatif ou d'erreur. */
    private static final String MESSAGE = "message";

    /** Service métier d'accès et de création des utilisateurs en base. */
    private final UtilisateurService utilisateurService;

    /** Encodeur BCrypt utilisé pour hacher le mot de passe lors de l'inscription. */
    private final PasswordEncoder passwordEncoder;

    /** Gestionnaire Spring Security vérifiant la validité du couple identifiant / mot de passe. */
    private final AuthenticationManager authenticationManager;

    /** Dépôt stockant et restaurant le {@link SecurityContext} dans l'objet {@code HttpSession} serveur. */
    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    /** Stratégie de gestion du contexte de sécurité attaché au thread de la requête courante. */
    private final SecurityContextHolderStrategy securityContextHolderStrategy =
            SecurityContextHolder.getContextHolderStrategy();

    /**
     * Construit le contrôleur d'authentification et d'inscription avec ses dépendances métiers et sécurité.
     *
     * @param utilisateurService    le service métier de gestion des utilisateurs
     * @param passwordEncoder       l'encodeur de mots de passe BCrypt
     * @param authenticationManager le gestionnaire d'authentification Spring Security
     */
    public AuthController(
            final UtilisateurService utilisateurService,
            final PasswordEncoder passwordEncoder,
            final AuthenticationManager authenticationManager) {
        this.utilisateurService = utilisateurService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Authentifie un utilisateur à partir d'un corps JSON ({@code application/json}), crée une session
     * HTTP côté serveur et déclenche l'envoi du cookie {@code HttpOnly} {@code JSESSIONID} au client.
     *
     * @param request      la charge utile JSON contenant {@code nomUtilisateur} et {@code motDePasse}
     * @param httpRequest  la requête servlet entrante dans laquelle la {@code HttpSession} est créée
     * @param httpResponse la réponse servlet sortante recevant l'en-tête {@code Set-Cookie}
     * @return une réponse HTTP 200 avec l'identifiant et le pseudo, ou 401 si les identifiants sont invalides
     */
    @PostMapping(value = "/req/connexion", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> connecter(
            @RequestBody(required = false) final LoginRequest request,
            final HttpServletRequest httpRequest,
            final HttpServletResponse httpResponse) {
        if (request == null) {
            return erreurConnexion();
        }
        return authentifier(request.nomUtilisateur(), request.motDePasse(), httpRequest, httpResponse);
    }

    /**
     * Authentifie un utilisateur à partir de paramètres de formulaire ({@code application/x-www-form-urlencoded}
     * ou paramètres de requête) et sauvegarde le contexte authentifié en session HTTP.
     *
     * @param nomUtilisateur le nom d'utilisateur saisi
     * @param motDePasse     le mot de passe en clair saisi
     * @param httpRequest    la requête servlet entrante
     * @param httpResponse   la réponse servlet sortante
     * @return une réponse HTTP 200 confirmant l'ouverture de session, ou 401 si les identifiants sont invalides
     */
    @PostMapping(value = "/req/connexion", consumes = "!application/json",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> connecterParFormulaire(
            @RequestParam(required = false) final String nomUtilisateur,
            @RequestParam(required = false) final String motDePasse,
            final HttpServletRequest httpRequest,
            final HttpServletResponse httpResponse) {
        return authentifier(nomUtilisateur, motDePasse, httpRequest, httpResponse);
    }

    /**
     * Vérifie si la requête courante porte un cookie {@code JSESSIONID} rattaché à une session valide
     * côté serveur et retourne l'identité ainsi que les rôles de l'utilisateur connecté.
     * <p>
     * Cet endpoint permet notamment au Front-End React de vérifier au chargement si la session mémoire
     * du serveur Spring Boot est toujours active (par exemple après un redémarrage backend ou un timeout).
     * </p>
     *
     * @param authentication l'objet {@link Authentication} restauré automatiquement depuis la session HTTP
     * @return les données de session de l'utilisateur (200) ou une erreur 401 si aucune session n'est active
     */
    @GetMapping(value = "/req/me", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> sessionCourante(final Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(MESSAGE, "Authentification requise."));
        }

        Map<String, Object> body = new HashMap<>();
        body.put(NOM_UTILISATEUR, authentication.getName());
        body.put("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList());
        utilisateurService.findByNomUtilisateur(authentication.getName())
                .ifPresent(u -> {
                    body.put("id", u.getId());
                    body.put("adresseMail", u.getAdresseMail());
                });
        return ResponseEntity.ok(body);
    }

    /**
     * Vérifie les identifiants auprès de l'{@link AuthenticationManager}, instancie un nouveau
     * {@link SecurityContext} isolé et l'enregistre dans la {@code HttpSession} via
     * {@link SecurityContextRepository#saveContext(SecurityContext, HttpServletRequest, HttpServletResponse)}.
     *
     * @param nomUtilisateur le pseudonyme à authentifier
     * @param motDePasse     le mot de passe en clair à comparer au hash BCrypt
     * @param httpRequest    la requête HTTP courante
     * @param httpResponse   la réponse HTTP courante
     * @return une réponse HTTP 200 en cas de succès, ou 401 en cas d'échec d'authentification
     */
    private ResponseEntity<?> authentifier(
            final String nomUtilisateur,
            final String motDePasse,
            final HttpServletRequest httpRequest,
            final HttpServletResponse httpResponse) {
        if (!StringUtils.hasText(nomUtilisateur) || !StringUtils.hasText(motDePasse)) {
            return erreurConnexion();
        }

        String usernameClean = nomUtilisateur.trim();

        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(usernameClean, motDePasse));

            SecurityContext context = securityContextHolderStrategy.createEmptyContext();
            context.setAuthentication(auth);
            securityContextHolderStrategy.setContext(context);
            securityContextRepository.saveContext(context, httpRequest, httpResponse);

            Map<String, Object> result = new HashMap<>();
            result.put(NOM_UTILISATEUR, auth.getName());
            utilisateurService.findByNomUtilisateur(auth.getName())
                    .ifPresent(u -> result.put("id", u.getId()));
            result.put(MESSAGE, "Connexion réussie.");
            LOG.info("Session HTTP ouverte pour l'utilisateur {} !", auth.getName());
            return ResponseEntity.ok(result);
        } catch (AuthenticationException exception) {
            LOG.warn("Échec d'authentification pour '{}': {}", usernameClean, exception.getMessage());
            return erreurConnexion();
        }
    }

    /**
     * Construit la réponse standardisée d'échec d'authentification (HTTP 401) avec un message
     * volontairement générique pour empêcher l'énumération des comptes existants.
     *
     * @return une réponse HTTP 401 contenant le message d'erreur générique en JSON
     */
    private ResponseEntity<Map<String, String>> erreurConnexion() {
        LOG.warn("Nom d'utilisateur ou mot de passe invalide");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(MESSAGE, "Nom d'utilisateur ou mot de passe invalide."));
    }

    /**
     * Inscrit un nouvel utilisateur en base MariaDB après validation des champs obligatoires,
     * du format de l'adresse e-mail, de l'unicité du pseudo/e-mail et du hachage BCrypt du mot de passe.
     *
     * @param request les données d'inscription du nouvel utilisateur
     * @return le profil créé (HTTP 201), une erreur de validation (HTTP 400) ou un conflit d'unicité (HTTP 409)
     */
    @PostMapping(value = "/req/inscription", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<String, Object>> creerUtilisateur(
            @RequestBody(required = false) final RegistrationRequest request) {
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
     * Construit une réponse JSON d'erreur uniforme associée au code de statut HTTP souhaité.
     *
     * @param status  le statut HTTP à retourner
     * @param message le message explicatif destiné au client
     * @return la réponse HTTP formatée en JSON
     */
    private ResponseEntity<Map<String, Object>> error(final HttpStatus status, final String message) {
        return ResponseEntity.status(status).body(Map.of(MESSAGE, message));
    }

    /**
     * Objet de transfert immuable représentant la charge utile JSON d'une demande d'inscription.
     *
     * @param nomUtilisateur le nom d'utilisateur unique souhaité
     * @param adresseMail    l'adresse e-mail unique de l'utilisateur
     * @param motDePasse     le mot de passe en clair destiné à être haché via BCrypt
     */
    public record RegistrationRequest(String nomUtilisateur,
                                      String adresseMail,
                                      String motDePasse) {}

    /**
     * Objet de transfert immuable représentant la charge utile JSON d'une demande de connexion.
     *
     * @param nomUtilisateur le nom d'utilisateur du compte
     * @param motDePasse     le mot de passe en clair à vérifier
     */
    public record LoginRequest(String nomUtilisateur, String motDePasse) {}
}
