package com.stageflow.exception;

public class ForbiddenOperationException
        extends RuntimeException {

    public ForbiddenOperationException(String message) {
        super(message);
    }
}
