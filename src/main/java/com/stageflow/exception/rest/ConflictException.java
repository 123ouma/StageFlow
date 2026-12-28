package com.stageflow.exception.rest;

// Levée quand une règle métier est violée (renvoie 409)
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
