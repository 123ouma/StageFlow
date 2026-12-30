package com.stageflow.exception.rest;

// Levée quand une ressource demandée n'existe pas (renvoie 404)
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
