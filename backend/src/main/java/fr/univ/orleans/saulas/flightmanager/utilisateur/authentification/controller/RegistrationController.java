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

@RestController
public class RegistrationController {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private static final Logger LOG = LoggerFactory.getLogger(RegistrationController.class);

    private final UtilisateurService utilisateurService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public RegistrationController(UtilisateurService utilisateurService,
                                  PasswordEncoder passwordEncoder,
                                  AuthenticationManager authenticationManager,
                                  JwtUtils jwtUtils) {
        this.utilisateurService = utilisateurService;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping(value = "/req/connexion", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> connecter(@RequestBody(required = false) LoginRequest request) {
        if (request == null) {
            return erreurConnexion();
        }
        return authentifier(request.nomUtilisateur(), request.motDePasse());
    }

    @PostMapping(value = "/req/connexion", consumes = "!application/json",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> connecterParFormulaire(
            @RequestParam(required = false) String nomUtilisateur,
            @RequestParam(required = false) String motDePasse) {
        return authentifier(nomUtilisateur, motDePasse);
    }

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
            result.put("nomUtilisateur", usernameClean);
            utilisateurService.findByNomUtilisateur(usernameClean)
                    .ifPresent(u -> result.put("id", u.getId()));
            result.put("message", "Connexion réussie.");
            return ResponseEntity.ok(result);
        } catch (AuthenticationException exception) {
            LOG.info("Échec d'authentification pour '{}': {}", usernameClean, exception.getMessage());
            return erreurConnexion();
        }
    }

    private ResponseEntity<Map<String, String>> erreurConnexion() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of("message", "Nom d'utilisateur ou mot de passe invalide."));
    }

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
        if (!EMAIL_PATTERN.matcher(adresseMail).matches()) {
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
        body.put("nomUtilisateur", cree.getNomUtilisateur());
        body.put("adresseMail", cree.getAdresseMail());
        body.put("message", "Compte créé avec succès.");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @GetMapping(value = {"/req/me", "/req/profil"}, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> profilConnecte(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return error(HttpStatus.UNAUTHORIZED, "Authentification requise.");
        }

        return utilisateurService.findByNomUtilisateur(authentication.getName())
                .<ResponseEntity<?>>map(utilisateur -> {
                    Map<String, Object> profil = new HashMap<>();
                    profil.put("id", utilisateur.getId());
                    profil.put("nomUtilisateur", utilisateur.getNomUtilisateur());
                    profil.put("adresseMail", utilisateur.getAdresseMail());
                    return ResponseEntity.ok(profil);
                })
                .orElseGet(() -> error(HttpStatus.NOT_FOUND, "Utilisateur introuvable."));
    }

    private ResponseEntity<Map<String, Object>> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }

    public record RegistrationRequest(String nomUtilisateur,
                                      String adresseMail,
                                      String motDePasse) {}

    public record LoginRequest(String nomUtilisateur, String motDePasse) {}
}
