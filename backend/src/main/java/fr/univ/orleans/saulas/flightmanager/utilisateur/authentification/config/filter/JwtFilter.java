package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.filter;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.security.JwtUtils;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtre HTTP Spring Security interceptant chaque requête entrante pour extraire,
 * valider le jeton JWT {@code Bearer} et alimenter le {@link SecurityContextHolder}.
 */
@Component
public class JwtFilter extends OncePerRequestFilter {

    private final UtilisateurService utilisateurService;
    private final JwtUtils jwtUtils;

    /**
     * Construit le filtre d'authentification JWT.
     *
     * @param utilisateurService le service permettant de charger les détails de l'utilisateur
     * @param jwtUtils           le composant utilitaire de lecture et de validation des jetons JWT
     */
    public JwtFilter(UtilisateurService utilisateurService, JwtUtils jwtUtils) {
        this.utilisateurService = utilisateurService;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Vérifie la présence d'un en-tête {@code Authorization: Bearer <token>} valide et authentifie
     * l'utilisateur correspondant dans le contexte de sécurité Spring pour la durée de la requête.
     *
     * @param request     la requête HTTP entrante
     * @param response    la réponse HTTP sortante
     * @param filterChain la chaîne de filtres de sécurité à poursuivre
     * @throws ServletException en cas d'erreur de traitement du filtre servlet
     * @throws IOException      en cas d'erreur d'entrée/sortie lors du filtrage
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7).trim();
            if (StringUtils.hasText(jwt)) {
                try {
                    String nomUtilisateur = jwtUtils.extraireNomUtilisateur(jwt);
                    if (StringUtils.hasText(nomUtilisateur)
                            && SecurityContextHolder.getContext().getAuthentication() == null) {
                        UserDetails userDetails = utilisateurService.loadUserByUsername(nomUtilisateur);
                        if (jwtUtils.validerToken(jwt, userDetails)) {
                            UsernamePasswordAuthenticationToken authenticationToken =
                                    new UsernamePasswordAuthenticationToken(
                                            userDetails,
                                            null,
                                            userDetails.getAuthorities());
                            authenticationToken.setDetails(
                                    new WebAuthenticationDetailsSource().buildDetails(request));
                            SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Token JWT invalide, expiré ou utilisateur introuvable : " + e.getMessage());
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
