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

@Component
public class JwtUtils {

    @Value("${app.secret-key}")
    private String secretKey;

    @Value("${app.expiration-time}")
    private Long expirationTime;

    public String genereToken(String nomUtilisateur) {
        Map<String, Object> claims = new HashMap<>();
        return creerToken(claims, nomUtilisateur);
    }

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

    public boolean validerToken(String token, UserDetails userDetails) {
        String nomUtilisateur = extraireNomUtilisateur(token);
        return nomUtilisateur != null
                && nomUtilisateur.equals(userDetails.getUsername())
                && !estExpireToken(token);
    }

    private boolean estExpireToken(String token) {
        return extraireDateExpiration(token).before(new Date());
    }

    private Date extraireDateExpiration(String token) {
        return extraireClaim(token, Claims::getExpiration);
    }

    public String extraireNomUtilisateur(String token) {
        return extraireClaim(token, Claims::getSubject);
    }

    private <T> T extraireClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getCleSecrete())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
