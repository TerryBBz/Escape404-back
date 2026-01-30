package com.escape404.escape404_back.config;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Gestionnaire global des exceptions pour les controllers REST
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Gère les RuntimeException lancées par les services
     * Retourne un 404 Not Found pour les entités non trouvées
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        String message = ex.getMessage();

        // Si le message contient des mots-clés d'entité non trouvée
        if (message != null && (message.toLowerCase().contains("non trouvée") ||
                               message.toLowerCase().contains("not found"))) {
            return ResponseEntity.notFound().build();
        }

        // Pour les autres RuntimeException, retourner 500
        return ResponseEntity.internalServerError().build();
    }
}