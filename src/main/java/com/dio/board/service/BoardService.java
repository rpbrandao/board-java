package com.dio.board.service;

import com.dio.board.exception.CardBlockedException;
import com.dio.board.exception.EntityNotFoundException;
import com.dio.board.exception.InvalidBoardOperationException;
import com.dio.board.model.*;
import com.dio.board.repository.BoardRepository;

import java.sql.SQLException;
import java.util.List;

/**
 * Business logic layer for the Kanban board.
 *
 * Enforces rules such as:
 * - A board must have exactly one INITIAL, FINAL, and CANCEL column.
 * - A blocked card cannot be moved.
 * - Cards move forward through columns; cancelling goes directly to CANCEL.
 */
public class BoardService {

    private final BoardRepository repository;

    public BoardService(BoardRepository repository) {
        this.repository = repository;
    }

    // ── Board operations ──────────────────────

    /**
     * Creates a new board with required columns.
     * Caller must provide at least INITIAL, FINAL, and CANCEL columns.
     */
    public Board createBoard(String name, List<BoardColumn> columns) throws SQLException {
        Board board = new Board(null, name);
        columns.forEach(board::addColumn);

        if (!board.isValid()) {
            throw new InvalidBoardOperationException(
                    "A board must have exactly one INITIAL, one FINAL, and one CANCEL column.");
        }

        repository.save(board);
        for (BoardColumn col : board.getColumns()) {
            repository.saveColumn(col);
        }
        return board;
    }

    public List<Board> listBoards() throws SQLException {
        return repository.findAll();
    }

    public Board getBoard(Long id) throws SQLException {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Board #" + id + " not found."));
    }

    public void deleteBoard(Long id) throws SQLException {
        getBoard(id); // validates existence
        repository.deleteById(id);
    }

    // ── Card operations ───────────────────────

    /**
     * Creates a new card in the INITIAL column of the board.
     */
    public Card createCard(Long boardId, String title, String description) throws SQLException {
        Board board = getBoard(boardId);
        BoardColumn initial = board.getInitialColumn()
                .orElseThrow(() -> new InvalidBoardOperationException(
                        "Board #" + boardId + " has no INITIAL column."));

        Card card = new Card(null, title, description);
        initial.addCard(card);
        repository.saveCard(card);
        return card;
    }

    /**
     * Advances a card to the next column.
     * Throws {@link CardBlockedException} if the card is blocked.
     */
    public Card moveCardForward(Long boardId, Long cardId) throws SQLException {
        Board board = getBoard(boardId);
        Card card = findCard(board, cardId);

        if (card.isBlocked()) {
            throw new CardBlockedException(cardId, card.getBlockReason());
        }

        BoardColumn current = card.getColumn();
        if (current.getKind().isFinal()) {
            throw new InvalidBoardOperationException("Card is already in the FINAL column.");
        }

        BoardColumn next = board.getNextColumn(current)
                .orElseThrow(() -> new InvalidBoardOperationException(
                        "No next column available."));

        current.removeCard(card);
        next.addCard(card);
        repository.saveCard(card);
        return card;
    }

    /**
     * Moves a card directly to the CANCEL column.
     */
    public Card cancelCard(Long boardId, Long cardId) throws SQLException {
        Board board = getBoard(boardId);
        Card card = findCard(board, cardId);

        BoardColumn cancelCol = board.getCancelColumn()
                .orElseThrow(() -> new InvalidBoardOperationException(
                        "Board #" + boardId + " has no CANCEL column."));

        card.getColumn().removeCard(card);
        cancelCol.addCard(card);
        repository.saveCard(card);
        return card;
    }

    /**
     * Blocks a card with a given reason.
     */
    public Card blockCard(Long boardId, Long cardId, String reason) throws SQLException {
        Board board = getBoard(boardId);
        Card card = findCard(board, cardId);

        if (card.isBlocked()) {
            throw new InvalidBoardOperationException("Card #" + cardId + " is already blocked.");
        }

        card.block(reason);
        repository.saveCard(card);
        return card;
    }

    /**
     * Unblocks a card.
     */
    public Card unblockCard(Long boardId, Long cardId) throws SQLException {
        Board board = getBoard(boardId);
        Card card = findCard(board, cardId);

        if (!card.isBlocked()) {
            throw new InvalidBoardOperationException("Card #" + cardId + " is not blocked.");
        }

        card.unblock();
        repository.saveCard(card);
        return card;
    }

    public void deleteCard(Long boardId, Long cardId) throws SQLException {
        Board board = getBoard(boardId);
        findCard(board, cardId); // validates existence
        repository.deleteCard(cardId);
    }

    // ── Private helpers ───────────────────────

    private Card findCard(Board board, Long cardId) {
        return board.getColumns().stream()
                .flatMap(col -> col.getCards().stream())
                .filter(c -> c.getId().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Card #" + cardId + " not found in board #" + board.getId()));
    }
}
