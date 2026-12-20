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

@Component
public class JwtFilter extends OncePerRequestFilter {

    private final UtilisateurService utilisateurService;
    private final JwtUtils jwtUtils;

    public JwtFilter(UtilisateurService utilisateurService, JwtUtils jwtUtils) {
        this.utilisateurService = utilisateurService;
        this.jwtUtils = jwtUtils;
    }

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
