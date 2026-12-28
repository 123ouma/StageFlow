package com.stageflow.dto;

import java.time.LocalDateTime;

// Format unique des erreurs renvoyées par l'API REST
public class ApiErrorDTO {

    // code HTTP (400, 401, 403, 404, 409)
    private int status;
    // message lisible
    private String message;
    // chemin de la requête qui a échoué
    private String path;
    // date et heure de l'erreur (format ISO 8601)
    private LocalDateTime timestamp;

    public ApiErrorDTO() {
    }

    public ApiErrorDTO(int status, String message, String path) {
        this.status = status;
        this.message = message;
        this.path = path;
        this.timestamp = LocalDateTime.now();
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
}
