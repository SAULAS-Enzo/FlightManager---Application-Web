package fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.security;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;

/**
 * Configuration principale de la sécurité Spring Security reposant sur les sessions HTTP ({@code JSESSIONID}).
 * <p>
 * Cette classe déclare l'ensemble des briques nécessaires à une authentification stateful entre
 * le client React et le serveur Spring Boot :
 * </p>
 * <ul>
 *   <li>le hachage des mots de passe avec {@link BCryptPasswordEncoder} ;</li>
 *   <li>la vérification des identifiants en base MariaDB via {@link DaoAuthenticationProvider} ;</li>
 *   <li>la politique CORS autorisant l'échange de cookies cross-origin ({@code allowCredentials(true)}) ;</li>
 *   <li>la création de session à la demande ({@link SessionCreationPolicy#IF_REQUIRED}) et sa destruction
 *       complète (mémoire serveur + cookie {@code JSESSIONID}) lors de l'appel à {@code /req/deconnexion}.</li>
 * </ul>
 */
@EnableMethodSecurity
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Constructeur par défaut de la configuration de sécurité Spring.
     */
    public SecurityConfig() {
    }

    /**
     * Fournit l'encodeur de mots de passe basé sur la fonction de hachage adaptative BCrypt
     * (générant automatiquement un sel aléatoire par mot de passe).
     *
     * @return une instance de {@link BCryptPasswordEncoder}
     */
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configure le fournisseur d'authentification Spring Security chargé de comparer le mot de passe
     * saisi au hash BCrypt stocké dans MariaDB via {@link UtilisateurService}.
     *
     * @param service         le service {@code UserDetailsService} chargeant les utilisateurs en base
     * @param passwordEncoder l'encodeur BCrypt utilisé pour vérifier l'empreinte du mot de passe
     * @return l'instance {@link AuthenticationProvider} configurée
     */
    @Bean
    AuthenticationProvider authenticationProvider(
            final UtilisateurService service,
            final PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(service);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Expose le gestionnaire d'authentification central {@link AuthenticationManager} afin qu'il puisse
     * être injecté dans {@code AuthController} lors du traitement des requêtes de connexion.
     *
     * @param configuration la configuration d'authentification interne de Spring Security
     * @return le {@link AuthenticationManager} prêt à authentifier les jetons {@code UsernamePassword}
     * @throws Exception si le gestionnaire d'authentification ne peut pas être initialisé
     */
    @Bean
    AuthenticationManager authenticationManager(final AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Configure la politique CORS (Cross-Origin Resource Sharing) indispensable pour que le navigateur
     * accepte le {@code Set-Cookie: JSESSIONID=...} et renvoie le cookie {@code JSESSIONID} entre
     * l'origine du Front-End (ex. {@code http://localhost:5173}) et celle du Backend ({@code :8080}).
     * <p>
     * Conformément au standard CORS, lorsque {@code allowCredentials} vaut {@code true}, la liste
     * des origines autorisées doit être explicite (le joker {@code "*"} est interdit par les navigateurs).
     * </p>
     *
     * @param allowedOrigins la liste des origines Front-End autorisées, séparées par des virgules
     * @return la source de configuration CORS {@link CorsConfigurationSource} appliquée à toutes les routes
     */
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173,http://localhost:4173,http://localhost:3000}")
            final String allowedOrigins) {
        CorsConfiguration config = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        config.setAllowedOrigins(origins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    /**
     * Définit la chaîne de filtres de sécurité HTTP de l'application :
     * <ul>
     *   <li>désactivation des formulaires HTML natifs et de HTTP Basic au profit d'une API REST JSON ;</li>
     *   <li>retour systématique de réponses JSON propres sur les erreurs {@code 401} et {@code 403} ;</li>
     *   <li>ouverture publique des routes d'authentification, de documentation OpenAPI et de lecture encyclopédique ;</li>
     *   <li>gestion d'état par session HTTP ({@link SessionCreationPolicy#IF_REQUIRED}) ;</li>
     *   <li>invalidation de la {@code HttpSession} serveur et effacement du cookie {@code JSESSIONID} sur {@code /req/deconnexion}.</li>
     * </ul>
     *
     * @param http                   le constructeur de sécurité HTTP fourni par Spring Security
     * @param authenticationProvider le fournisseur d'authentification DAO relié à MariaDB
     * @return la chaîne de filtres {@link SecurityFilterChain} construite
     * @throws Exception en cas d'erreur lors de la construction de la chaîne de sécurité
     */
    @Bean
    SecurityFilterChain securityFilterChain(
            final HttpSecurity http,
            final AuthenticationProvider authenticationProvider) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .authenticationProvider(authenticationProvider)
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, authException) -> {
                            response.setStatus(HttpStatus.UNAUTHORIZED.value());
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"message\":\"Authentification requise.\"}");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.setStatus(HttpStatus.FORBIDDEN.value());
                            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            response.getWriter().write("{\"message\":\"Accès refusé.\"}");
                        }))
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    auth.requestMatchers(
                            "/req/connexion",
                            "/req/inscription",
                            "/req/deconnexion",
                            "/error",
                            "/actuator/health",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/api-docs/**",
                            "/uploads/**",
                            "/css/**",
                            "/js/**",
                            "/api/**",
                            "/images/**").permitAll();
                    auth.requestMatchers(HttpMethod.GET, "/encyclopedie/**").permitAll();
                    auth.requestMatchers("/api/admin/**").hasRole("ADMIN");
                    auth.anyRequest().authenticated();
                })
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .logout(logout -> logout
                        .logoutUrl("/req/deconnexion")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((req, res, auth) -> {
                            res.setStatus(HttpStatus.OK.value());
                            res.setCharacterEncoding(StandardCharsets.UTF_8.name());
                            res.setContentType(MediaType.APPLICATION_JSON_VALUE);
                            res.getWriter().write("{\"message\":\"Déconnexion réussie.\"}");
                        }))
                .build();
    }
}
