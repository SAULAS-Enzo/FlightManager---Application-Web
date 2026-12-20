package fr.univ.orleans.saulas.flightmanager.exceptions;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Gestionnaire global des exceptions REST permettant d'uniformiser les réponses d'erreur JSON de l'API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Intercepte les erreurs de désérialisation lorsque le corps JSON de la requête est mal formé ou illisible.
     *
     * @param exception l'exception levée lors de la lecture du message HTTP
     * @return une réponse HTTP 400 contenant un message explicite
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleUnreadableBody(HttpMessageNotReadableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "Corps de requête JSON invalide."));
    }

    /**
     * Intercepte les erreurs de conversion de type sur les paramètres d'URL ou de requête.
     *
     * @param exception l'exception indiquant une incompatibilité de type d'argument
     * @return une réponse HTTP 400 contenant un message explicite
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, String>> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "Paramètre de requête invalide."));
    }

    /**
     * Intercepte les violations de contraintes d'intégrité ou d'unicité en base de données.
     *
     * @param exception l'exception d'intégrité des données remontée par la couche de persistance
     * @return une réponse HTTP 409 indiquant un conflit de données
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDataIntegrity(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("message", "Conflit de données : contrainte d'intégrité ou d'unicité violée."));
    }
}
