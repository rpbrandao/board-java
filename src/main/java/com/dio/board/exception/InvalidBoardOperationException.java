package com.dio.board.exception;

/** Thrown when a board operation violates business rules. */
public class InvalidBoardOperationException extends RuntimeException {
    public InvalidBoardOperationException(String message) { super(message); }
}
