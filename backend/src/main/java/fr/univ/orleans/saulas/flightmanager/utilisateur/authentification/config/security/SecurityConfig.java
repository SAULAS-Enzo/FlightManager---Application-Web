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
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.config.filter.JwtFilter;
import fr.univ.orleans.saulas.flightmanager.utilisateur.authentification.service.UtilisateurService;

/**
 * Configuration principale de Spring Security : encodage des mots de passe, politique CORS,
 * authentification stateless par jeton JWT et règles d'autorisation des endpoints HTTP.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Fournit l'encodeur de mots de passe basé sur l'algorithme BCrypt.
     *
     * @return une instance de {@link BCryptPasswordEncoder}
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Configure le fournisseur d'authentification appuyé sur le service utilisateur et BCrypt.
     *
     * @param service         le service de chargement des utilisateurs
     * @param passwordEncoder l'encodeur de mots de passe utilisé pour la vérification
     * @return le {@link AuthenticationProvider} configuré
     */
    @Bean
    public AuthenticationProvider authenticationProvider(UtilisateurService service, PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(service);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * Expose le gestionnaire d'authentification Spring Security en tant que bean injectable.
     *
     * @param configuration la configuration d'authentification Spring
     * @return le {@link AuthenticationManager} de l'application
     * @throws Exception si le gestionnaire d'authentification ne peut pas être initialisé
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    /**
     * Configure la politique CORS autorisant les origines du Front-End à appeler l'API REST.
     *
     * @param allowedOrigins la liste des origines autorisées séparées par des virgules
     * @return la source de configuration CORS {@link CorsConfigurationSource}
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173,http://localhost:4173,http://localhost:3000}") String allowedOrigins) {
        CorsConfiguration configuration = new CorsConfiguration();
        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        configuration.setAllowedOrigins(origins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Définit la chaîne de filtres de sécurité HTTP (stateless, gestion JSON des erreurs 401/403,
     * routes publiques et insertion du filtre {@link JwtFilter}).
     *
     * @param httpSecurity           le constructeur de sécurité HTTP Spring
     * @param authenticationProvider le fournisseur d'authentification DAO
     * @param jwtFilter              le filtre de validation des jetons JWT
     * @return la chaîne de filtres {@link SecurityFilterChain} construite
     * @throws Exception en cas d'erreur lors de la configuration de la sécurité HTTP
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity httpSecurity,
            AuthenticationProvider authenticationProvider,
            JwtFilter jwtFilter) throws Exception {
        return httpSecurity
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
                .authorizeHttpRequests(registry -> {
                    registry.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    registry.requestMatchers(
                            "/req/connexion",
                            "/req/inscription",
                            "/error",
                            "/actuator/health",
                            "/swagger-ui/**",
                            "/swagger-ui.html",
                            "/v3/api-docs/**",
                            "/api-docs/**",
                            "/uploads/**",
                            "/css/**",
                            "/js/**",
                            "/images/**").permitAll();
                    registry.requestMatchers(HttpMethod.GET, "/encyclopedie/**").permitAll();
                    registry.anyRequest().authenticated();
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
