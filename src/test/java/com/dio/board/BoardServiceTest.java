package com.dio.board;

import com.dio.board.exception.CardBlockedException;
import com.dio.board.exception.InvalidBoardOperationException;
import com.dio.board.model.*;
import com.dio.board.repository.BoardRepository;
import com.dio.board.service.BoardService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BoardService — unit tests")
class BoardServiceTest {

    @Mock  BoardRepository repository;
    @InjectMocks BoardService service;

    private Board sampleBoard() {
        Board board = new Board(1L, "Test Board");
        board.addColumn(new BoardColumn(1L, "To Do",     0, BoardColumnKindEnum.INITIAL));
        board.addColumn(new BoardColumn(2L, "In Progress",1, BoardColumnKindEnum.PENDING));
        board.addColumn(new BoardColumn(3L, "Done",      2, BoardColumnKindEnum.FINAL));
        board.addColumn(new BoardColumn(4L, "Cancelled", 3, BoardColumnKindEnum.CANCEL));
        return board;
    }

    // ── createBoard ───────────────────────────

    @Test
    @DisplayName("createBoard — happy path creates board and columns")
    void createBoard_happyPath() throws SQLException {
        when(repository.save(any())).thenAnswer(inv -> {
            Board b = inv.getArgument(0); b.setId(1L); return b;
        });
        when(repository.saveColumn(any())).thenAnswer(inv -> {
            BoardColumn c = inv.getArgument(0); c.setId(1L); return c;
        });

        List<BoardColumn> cols = List.of(
                new BoardColumn(null, "To Do",     0, BoardColumnKindEnum.INITIAL),
                new BoardColumn(null, "Done",      1, BoardColumnKindEnum.FINAL),
                new BoardColumn(null, "Cancelled", 2, BoardColumnKindEnum.CANCEL)
        );

        Board result = service.createBoard("My Board", cols);

        assertNotNull(result.getId());
        assertEquals("My Board", result.getName());
        verify(repository).save(any(Board.class));
        verify(repository, times(3)).saveColumn(any(BoardColumn.class));
    }

    @Test
    @DisplayName("createBoard — throws when missing CANCEL column")
    void createBoard_missingCancel_throws() {
        List<BoardColumn> cols = List.of(
                new BoardColumn(null, "To Do", 0, BoardColumnKindEnum.INITIAL),
                new BoardColumn(null, "Done",  1, BoardColumnKindEnum.FINAL)
        );

        assertThrows(InvalidBoardOperationException.class,
                () -> service.createBoard("Bad Board", cols));
        verifyNoInteractions(repository);
    }

    // ── moveCardForward ───────────────────────

    @Test
    @DisplayName("moveCardForward — card advances to next column")
    void moveCardForward_advancesColumn() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task A", "desc");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));
        when(repository.saveCard(any())).thenReturn(card);

        Card moved = service.moveCardForward(1L, 10L);

        assertEquals("In Progress", moved.getColumn().getName());
    }

    @Test
    @DisplayName("moveCardForward — blocked card throws CardBlockedException")
    void moveCardForward_blocked_throws() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task B", "desc");
        card.block("Waiting for review");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));

        assertThrows(CardBlockedException.class,
                () -> service.moveCardForward(1L, 10L));
        verify(repository, never()).saveCard(any());
    }

    @Test
    @DisplayName("moveCardForward — card at FINAL column throws")
    void moveCardForward_alreadyFinal_throws() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task C", "desc");
        board.getFinalColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));

        assertThrows(InvalidBoardOperationException.class,
                () -> service.moveCardForward(1L, 10L));
    }

    // ── cancelCard ────────────────────────────

    @Test
    @DisplayName("cancelCard — moves card to CANCEL column")
    void cancelCard_movesToCancelColumn() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task D", "desc");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));
        when(repository.saveCard(any())).thenReturn(card);

        Card cancelled = service.cancelCard(1L, 10L);

        assertEquals(BoardColumnKindEnum.CANCEL, cancelled.getColumn().getKind());
    }

    // ── blockCard / unblockCard ───────────────

    @Test
    @DisplayName("blockCard — sets blocked flag and reason")
    void blockCard_setsBlockedState() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task E", "desc");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));
        when(repository.saveCard(any())).thenReturn(card);

        Card blocked = service.blockCard(1L, 10L, "Dependency missing");

        assertTrue(blocked.isBlocked());
        assertEquals("Dependency missing", blocked.getBlockReason());
    }

    @Test
    @DisplayName("blockCard — already blocked card throws")
    void blockCard_alreadyBlocked_throws() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task F", "desc");
        card.block("First reason");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));

        assertThrows(InvalidBoardOperationException.class,
                () -> service.blockCard(1L, 10L, "Second reason"));
    }

    @Test
    @DisplayName("unblockCard — clears blocked state")
    void unblockCard_clearsBlockedState() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task G", "desc");
        card.block("Some reason");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));
        when(repository.saveCard(any())).thenReturn(card);

        Card unblocked = service.unblockCard(1L, 10L);

        assertFalse(unblocked.isBlocked());
        assertNull(unblocked.getBlockReason());
    }

    @Test
    @DisplayName("unblockCard — not blocked card throws")
    void unblockCard_notBlocked_throws() throws SQLException {
        Board board = sampleBoard();
        Card card = new Card(10L, "Task H", "desc");
        board.getInitialColumn().get().addCard(card);

        when(repository.findById(1L)).thenReturn(Optional.of(board));

        assertThrows(InvalidBoardOperationException.class,
                () -> service.unblockCard(1L, 10L));
    }
}
