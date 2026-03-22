package com.dio.board.exception;

/** Thrown when an entity is not found in the repository. */
public class EntityNotFoundException extends RuntimeException {
    public EntityNotFoundException(String message) { super(message); }
}
