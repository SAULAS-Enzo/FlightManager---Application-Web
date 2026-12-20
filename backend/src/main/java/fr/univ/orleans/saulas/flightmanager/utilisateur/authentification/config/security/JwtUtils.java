package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.security;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

/**
 * Composant utilitaire chargé de la génération, de la signature, de l'analyse
 * et de la validation des jetons d'authentification JWT.
 */
@Component
public class JwtUtils {

    @Value("${app.secret-key}")
    private String secretKey;

    @Value("${app.expiration-time}")
    private Long expirationTime;

    /**
     * Génère un nouveau jeton JWT signé pour le nom d'utilisateur fourni.
     *
     * @param nomUtilisateur l'identifiant (username) du sujet du jeton
     * @return la chaîne JWT compacte signée
     */
    public String genereToken(String nomUtilisateur) {
        Map<String, Object> claims = new HashMap<>();
        return creerToken(claims, nomUtilisateur);
    }

    /**
     * Construit et signe un jeton JWT contenant les revendications (claims) et le sujet spécifiés.
     *
     * @param claims         les revendications personnalisées à inclure dans le jeton
     * @param nomUtilisateur le nom d'utilisateur associé au champ {@code sub}
     * @return le jeton JWT signé en HS256
     */
    private String creerToken(Map<String, Object> claims, String nomUtilisateur) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(nomUtilisateur)
                .setIssuedAt(new Date(now))
                .setExpiration(new Date(now + expirationTime))
                .signWith(getCleSecrete(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Dérive la clé cryptographique HMAC-SHA256 à partir de la clé secrète configurée.
     *
     * @return la clé secrète {@link Key} compatible HS256
     */
    private Key getCleSecrete() {
        byte[] keyBytes = secretKey.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            try {
                keyBytes = MessageDigest.getInstance("SHA-256").digest(keyBytes);
            } catch (NoSuchAlgorithmException e) {
                throw new IllegalStateException("Algorithme SHA-256 indisponible", e);
            }
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Vérifie qu'un jeton JWT correspond bien à l'utilisateur attendu et n'est pas expiré.
     *
     * @param token       le jeton JWT à valider
     * @param userDetails les détails de l'utilisateur de référence
     * @return {@code true} si le jeton est valide et non expiré, {@code false} sinon
     */
    public boolean validerToken(String token, UserDetails userDetails) {
        String nomUtilisateur = extraireNomUtilisateur(token);
        return nomUtilisateur != null
                && nomUtilisateur.equals(userDetails.getUsername())
                && !estExpireToken(token);
    }

    /**
     * Indique si la date d'expiration du jeton JWT est dépassée.
     *
     * @param token le jeton JWT à contrôler
     * @return {@code true} si le jeton est expiré, {@code false} sinon
     */
    private boolean estExpireToken(String token) {
        return extraireDateExpiration(token).before(new Date());
    }

    /**
     * Extrait la date d'expiration ({@code exp}) contenue dans un jeton JWT.
     *
     * @param token le jeton JWT à analyser
     * @return la date d'expiration du jeton
     */
    private Date extraireDateExpiration(String token) {
        return extraireClaim(token, Claims::getExpiration);
    }

    /**
     * Extrait le nom d'utilisateur ({@code sub}) contenu dans un jeton JWT.
     *
     * @param token le jeton JWT à analyser
     * @return le nom d'utilisateur porté par le jeton
     */
    public String extraireNomUtilisateur(String token) {
        return extraireClaim(token, Claims::getSubject);
    }

    /**
     * Extrait une revendication spécifique du jeton JWT à l'aide d'une fonction de résolution.
     *
     * @param <T>            le type de la valeur extraite
     * @param token          le jeton JWT à analyser
     * @param claimsResolver la fonction permettant d'extraire la revendication souhaitée
     * @return la valeur de la revendication extraite
     */
    private <T> T extraireClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Analyse le jeton JWT, vérifie sa signature cryptographique et retourne l'ensemble de ses revendications.
     *
     * @param token le jeton JWT signé
     * @return l'objet {@link Claims} contenant toutes les revendications du jeton
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getCleSecrete())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
