package com.dio.board;

import com.dio.board.model.*;
import org.junit.jupiter.api.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Board model — unit tests")
class BoardModelTest {

    private Board buildDefaultBoard() {
        Board board = new Board(1L, "Test");
        board.addColumn(new BoardColumn(1L, "To Do",       0, BoardColumnKindEnum.INITIAL));
        board.addColumn(new BoardColumn(2L, "In Progress", 1, BoardColumnKindEnum.PENDING));
        board.addColumn(new BoardColumn(3L, "Done",        2, BoardColumnKindEnum.FINAL));
        board.addColumn(new BoardColumn(4L, "Cancelled",   3, BoardColumnKindEnum.CANCEL));
        return board;
    }

    @Test @DisplayName("Board.isValid() — valid board returns true")
    void boardIsValid_returnsTrue() {
        assertTrue(buildDefaultBoard().isValid());
    }

    @Test @DisplayName("Board.isValid() — missing CANCEL returns false")
    void boardIsValid_missingCancel_returnsFalse() {
        Board board = new Board(1L, "Broken");
        board.addColumn(new BoardColumn(1L, "To Do", 0, BoardColumnKindEnum.INITIAL));
        board.addColumn(new BoardColumn(2L, "Done",  1, BoardColumnKindEnum.FINAL));
        assertFalse(board.isValid());
    }

    @Test @DisplayName("Board.getNextColumn() — skips CANCEL column")
    void getNextColumn_skipsCancelColumn() {
        Board board = new Board(1L, "Test");
        BoardColumn initial  = new BoardColumn(1L, "To Do",     0, BoardColumnKindEnum.INITIAL);
        BoardColumn cancel   = new BoardColumn(2L, "Cancelled", 1, BoardColumnKindEnum.CANCEL);
        BoardColumn finalCol = new BoardColumn(3L, "Done",      2, BoardColumnKindEnum.FINAL);
        board.addColumn(initial);
        board.addColumn(cancel);
        board.addColumn(finalCol);

        Optional<BoardColumn> next = board.getNextColumn(initial);
        assertTrue(next.isPresent());
        assertEquals("Done", next.get().getName());
    }

    @Test @DisplayName("Board.getNextColumn() — returns empty at FINAL")
    void getNextColumn_atFinal_returnsEmpty() {
        Board board = buildDefaultBoard();
        Optional<BoardColumn> next = board.getNextColumn(board.getFinalColumn().get());
        assertTrue(next.isEmpty());
    }

    @Test @DisplayName("Card.block() — sets blocked state correctly")
    void cardBlock_setsState() {
        Card card = new Card(1L, "Task", "desc");
        card.block("Awaiting approval");
        assertTrue(card.isBlocked());
        assertEquals("Awaiting approval", card.getBlockReason());
    }

    @Test @DisplayName("Card.block() — blank reason throws")
    void cardBlock_blankReason_throws() {
        Card card = new Card(1L, "Task", "desc");
        assertThrows(IllegalArgumentException.class, () -> card.block(""));
        assertThrows(IllegalArgumentException.class, () -> card.block("  "));
        assertThrows(IllegalArgumentException.class, () -> card.block(null));
    }

    @Test @DisplayName("Card.unblock() — clears blocked state")
    void cardUnblock_clearsState() {
        Card card = new Card(1L, "Task", "desc");
        card.block("reason");
        card.unblock();
        assertFalse(card.isBlocked());
        assertNull(card.getBlockReason());
    }

    @Test @DisplayName("BoardColumn.cardCount() — reflects added cards")
    void boardColumn_cardCount() {
        BoardColumn col = new BoardColumn(1L, "To Do", 0, BoardColumnKindEnum.INITIAL);
        assertEquals(0, col.cardCount());
        col.addCard(new Card(1L, "A", ""));
        col.addCard(new Card(2L, "B", ""));
        assertEquals(2, col.cardCount());
    }
}
