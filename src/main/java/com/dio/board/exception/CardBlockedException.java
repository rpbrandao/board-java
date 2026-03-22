package com.dio.board.exception;

/** Thrown when trying to move a card that is currently blocked. */
public class CardBlockedException extends RuntimeException {
    public CardBlockedException(Long cardId, String reason) {
        super("Card #" + cardId + " is blocked: " + reason);
    }
}
